package com.example.phonestream.protocol;

/** Wire-level constants shared by the API-29 sender and API-22 receiver. */
public final class ProtocolConstants {
    public static final int MAGIC = 0x50535452; // "PSTR"
    public static final int VERSION = 1;
    public static final int MAX_CODED_WIDTH = 1920;
    public static final int MAX_CODED_HEIGHT = 1088;
    public static final int INITIAL_FRAME_RATE = 30;

    private ProtocolConstants() {
    }
}
