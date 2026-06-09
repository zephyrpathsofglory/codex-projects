BINARY  = tailscale-port-forward
LDFLAGS = -s -w

.PHONY: build build-universal install uninstall clean

build:
	go build -ldflags "$(LDFLAGS)" -o $(BINARY) .

build-universal:
	GOOS=darwin GOARCH=arm64 go build -ldflags "$(LDFLAGS)" -o $(BINARY).arm64 .
	GOOS=darwin GOARCH=amd64 go build -ldflags "$(LDFLAGS)" -o $(BINARY).amd64 .
	lipo -create -output $(BINARY) $(BINARY).arm64 $(BINARY).amd64
	rm -f $(BINARY).arm64 $(BINARY).amd64

install: build-universal
	sudo bash install.sh

uninstall:
	sudo bash uninstall.sh

clean:
	rm -f $(BINARY) $(BINARY).arm64 $(BINARY).amd64
