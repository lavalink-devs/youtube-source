package dev.lavalink.youtube.utils;

import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;

public class StringTools {
    public static String defaultOnNullOrEmpty(String s, String def) {
        return DataFormatTools.isNullOrEmpty(s) ? def : s;
    }
}
