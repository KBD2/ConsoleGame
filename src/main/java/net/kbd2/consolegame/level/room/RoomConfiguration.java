package net.kbd2.consolegame.level.room;

public enum RoomConfiguration {
    SMALL(20, 10),
    MEDIUM(40, 20),
    LARGE(100, 50);


    public final int width;
    public final int height;

    RoomConfiguration(int width, int height) {
        this.width = width;
        this.height = height;
    }
}
