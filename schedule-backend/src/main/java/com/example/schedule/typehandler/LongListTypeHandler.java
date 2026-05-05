package com.example.schedule.typehandler;

import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes(List.class)
public class LongListTypeHandler extends JsonListTypeHandler<Long> {
    public LongListTypeHandler() {
        super(Long.class);
    }
}
