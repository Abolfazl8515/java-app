package com.example.statisticalcharts;

import java.io.Serializable;

public class DataItem implements Serializable {
    private final String title;
    private final double value;

    public DataItem(String title, double value) {
        this.title = title;
        this.value = value;
    }

    public String getTitle() {
        return title;
    }

    public double getValue() {
        return value;
    }
}
