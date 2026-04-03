package com.gezicoding.authenservice.utils;

import java.util.Random;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/18
 */
public class RandomNumUtils {

    public static String getRandomNum(){
        Random random = new Random();
        int num = random.nextInt(900000) + 100000;
        return String.format("%06d", num);
    }
}
