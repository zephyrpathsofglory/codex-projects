package main

import (
	"encoding/json"
	"fmt"
	"io"
	"log"
	"net"
	"os"
	"os/exec"
	"os/signal"
	"strings"
	"sync"
	"syscall"
	"time"
)

type PortRule struct {
	LocalPort  int `json:"local_port"`
	RemotePort int `json:"remote_port"` // optional, defaults to local_port
}

type Config struct {
	Ports         []PortRule `json:"ports"`
	CheckInterval int        `json:"check_interval_seconds"`
	LogFile       string     `json:"log_file"`
}

func (r PortRule) effectiveRemotePort() int {
	if r.RemotePort == 0 {
		return r.LocalPort
	}
	return r.RemotePort
}

func getTailscaleIP() (string, error) {
	cmd := exec.Command("tailscale", "ip", "-4")
	output, err := cmd.Output()
	if err != nil {
		return "", fmt.Errorf("tailscale ip -4: %w", err)
	}
	ip := strings.TrimSpace(string(output))
	if net.ParseIP(ip) == nil {
		return "", fmt.Errorf("invalid IP from tailscale: %q", ip)
	}
	return ip, nil
}

// forwarder listens on listenAddr and proxies TCP to targetAddr.
type forwarder struct {
	listenAddr string
	targetAddr string
	listener   net.Listener
	done       chan struct{}
	once       sync.Once
}

func newForwarder(tailscaleIP string, rule PortRule) *forwarder {
	return &forwarder{
		listenAddr: fmt.Sprintf("%s:%d", tailscaleIP, rule.effectiveRemotePort()),
		targetAddr: fmt.Sprintf("127.0.0.1:%d", rule.LocalPort),
		done:       make(chan struct{}),
	}
}

func (f *forwarder) start() error {
	ln, err := net.Listen("tcp", f.listenAddr)
	if err != nil {
		return fmt.Errorf("listen %s: %w", f.listenAddr, err)
	}
	f.listener = ln
	log.Printf("forwarding %s -> %s", f.listenAddr, f.targetAddr)
	go f.accept()
	return nil
}

func (f *forwarder) stop() {
	f.once.Do(func() {
		close(f.done)
		if f.listener != nil {
			f.listener.Close()
		}
	})
}

func (f *forwarder) accept() {
	for {
		conn, err := f.listener.Accept()
		if err != nil {
			select {
			case <-f.done:
			default:
				log.Printf("accept %s: %v", f.listenAddr, err)
			}
			return
		}
		go f.proxy(conn)
	}
}

func (f *forwarder) proxy(src net.Conn) {
	defer src.Close()
	dst, err := net.DialTimeout("tcp", f.targetAddr, 5*time.Second)
	if err != nil {
		log.Printf("dial %s: %v", f.targetAddr, err)
		return
	}
	defer dst.Close()

	var wg sync.WaitGroup
	wg.Add(2)
	go func() {
		defer wg.Done()
		io.Copy(dst, src)
		if tc, ok := dst.(*net.TCPConn); ok {
			tc.CloseWrite()
		}
	}()
	go func() {
		defer wg.Done()
		io.Copy(src, dst)
		if tc, ok := src.(*net.TCPConn); ok {
			tc.CloseWrite()
		}
	}()
	wg.Wait()
}

// manager tracks active forwarders and restarts them when the Tailscale IP changes.
type manager struct {
	config     Config
	mu         sync.Mutex
	currentIP  string
	forwarders []*forwarder
}

func newManager(cfg Config) *manager {
	return &manager{config: cfg}
}

func (m *manager) sync() {
	ip, err := getTailscaleIP()
	if err != nil {
		log.Printf("warning: %v (will retry)", err)
		return
	}

	m.mu.Lock()
	defer m.mu.Unlock()

	if ip == m.currentIP {
		return
	}

	if m.currentIP != "" {
		log.Printf("tailscale IP changed %s -> %s, restarting forwarders", m.currentIP, ip)
	} else {
		log.Printf("tailscale IP: %s", ip)
	}

	for _, f := range m.forwarders {
		f.stop()
	}
	m.forwarders = nil
	m.currentIP = ip

	for _, rule := range m.config.Ports {
		f := newForwarder(ip, rule)
		if err := f.start(); err != nil {
			log.Printf("error: %v", err)
			continue
		}
		m.forwarders = append(m.forwarders, f)
	}
}

func (m *manager) stopAll() {
	m.mu.Lock()
	defer m.mu.Unlock()
	for _, f := range m.forwarders {
		f.stop()
	}
	m.forwarders = nil
}

func loadConfig(path string) (Config, error) {
	data, err := os.ReadFile(path)
	if err != nil {
		return Config{}, err
	}
	var cfg Config
	if err := json.Unmarshal(data, &cfg); err != nil {
		return Config{}, err
	}
	if cfg.CheckInterval <= 0 {
		cfg.CheckInterval = 30
	}
	return cfg, nil
}

func main() {
	configPath := "/etc/tailscale-port-forward/config.json"
	if len(os.Args) > 1 {
		configPath = os.Args[1]
	}

	cfg, err := loadConfig(configPath)
	if err != nil {
		log.Fatalf("config: %v", err)
	}

	if cfg.LogFile != "" {
		f, err := os.OpenFile(cfg.LogFile, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0644)
		if err != nil {
			log.Fatalf("log file: %v", err)
		}
		defer f.Close()
		log.SetOutput(f)
	}

	log.Printf("tailscale-port-forward starting, %d port rule(s)", len(cfg.Ports))

	mgr := newManager(cfg)
	mgr.sync()

	ticker := time.NewTicker(time.Duration(cfg.CheckInterval) * time.Second)
	defer ticker.Stop()

	sigs := make(chan os.Signal, 1)
	signal.Notify(sigs, syscall.SIGTERM, syscall.SIGINT)

	for {
		select {
		case <-ticker.C:
			mgr.sync()
		case s := <-sigs:
			log.Printf("received %v, shutting down", s)
			mgr.stopAll()
			return
		}
	}
}
