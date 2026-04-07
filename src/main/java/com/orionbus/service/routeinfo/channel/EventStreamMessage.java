package com.orionbus.service.routeinfo.channel;

public record EventStreamMessage(
    String id,
    String signingTimestamp,
    String signature,
    String timestamp,
    String data,
    String eventSource,
    Boolean prod) {
  public static final class Builder {
    private String id;
    private String signingTimestamp;
    private String signature;
    private String timestamp;
    private String data;
    private String eventSource;
    private Boolean prod;

    public Builder id(String id) {
      this.id = id;
      return this;
    }

    public Builder signingTimestamp(String signingTimestamp) {
      this.signingTimestamp = signingTimestamp;
      return this;
    }

    public Builder signature(String signature) {
      this.signature = signature;
      return this;
    }

    public Builder timestamp(String timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    public Builder data(String data) {
      this.data = data;
      return this;
    }

    public Builder eventSource(String eventSource) {
      this.eventSource = eventSource;
      return this;
    }

    public Builder prod(Boolean prod) {
      this.prod = prod;
      return this;
    }

    public EventStreamMessage build() {
      return new EventStreamMessage(
          id, signingTimestamp, signature, timestamp, data, eventSource, prod);
    }
  }
}
