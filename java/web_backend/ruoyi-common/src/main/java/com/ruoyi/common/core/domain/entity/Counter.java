package com.ruoyi.common.core.domain.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Objects;

@Document(collection = "counters")
public class Counter {
    @Id
    private String id;
    private long sequenceValue;

    public Counter() {
    }

    public Counter(String id, long sequenceValue) {
        this.id = id;
        this.sequenceValue = sequenceValue;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getSequenceValue() {
        return sequenceValue;
    }

    public void setSequenceValue(long sequenceValue) {
        this.sequenceValue = sequenceValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Counter counter = (Counter) o;
        return sequenceValue == counter.sequenceValue &&
                Objects.equals(id, counter.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sequenceValue);
    }

    @Override
    public String toString() {
        return "Counter{" +
                "id='" + id + '\'' +
                ", sequenceValue=" + sequenceValue +
                '}';
    }
}
