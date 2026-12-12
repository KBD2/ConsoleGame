package net.kbd2.consolegame.util;

import java.util.List;
import java.util.Random;

public class RandUtil {
    private static final Random random = new Random();

    public static double uniform() {
        return random.nextDouble();
    }

    public static int from(int lower, int upper) {
        return (int) (random.nextDouble() * (upper - lower) + lower);
    }

    public static <T> T list(List<T> list) {
        return list.get(random.nextInt(list.size()));
    }

    public static <T> T array(T[] array) {
        return array[random.nextInt(array.length)];
    }
}
