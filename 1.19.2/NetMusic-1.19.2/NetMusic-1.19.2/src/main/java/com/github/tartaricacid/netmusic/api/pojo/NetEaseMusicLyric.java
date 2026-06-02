package com.github.tartaricacid.netmusic.api.pojo;

import com.google.gson.annotations.SerializedName;

import javax.annotation.Nullable;

public class NetEaseMusicLyric {
    @SerializedName("code")
    private int code;
    @Nullable
    @SerializedName("lrc")
    private Lyric original;
    @Nullable
    @SerializedName("tlyric")
    private Lyric translation;

    public int code() {
        return code;
    }

    @Nullable
    public Lyric original() {
        return original;
    }

    @Nullable
    public Lyric translation() {
        return translation;
    }

    public static class Lyric {
        @SerializedName("lyric")
        private String lyric;

        public String lyric() {
            return lyric;
        }
    }
}
