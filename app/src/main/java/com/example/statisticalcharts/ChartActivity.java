package com.example.statisticalcharts;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import android.app.Activity;

import java.util.ArrayList;

public class ChartActivity extends Activity {

    public static final String EXTRA_ITEMS = "com.example.statisticalcharts.ITEMS";

    private ChartView chartView;
    private TextView chartTitle;
    private ArrayList<DataItem> items;

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        chartView = findViewById(R.id.chartView);
        chartTitle = findViewById(R.id.chartTitle);

        items = (ArrayList<DataItem>) getIntent().getSerializableExtra(EXTRA_ITEMS);

        if (items == null || items.size() < 2) {
            Toast.makeText(this, "اطلاعات کافی برای رسم نمودار وجود ندارد",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        findViewById(R.id.barButton).setOnClickListener(v -> showChart(ChartView.TYPE_BAR));
        findViewById(R.id.lineButton).setOnClickListener(v -> showChart(ChartView.TYPE_LINE));
        findViewById(R.id.pieButton).setOnClickListener(v -> showChart(ChartView.TYPE_PIE));

        showChart(ChartView.TYPE_BAR);
    }

    private void showChart(int type) {
        chartView.setData(items);
        chartView.setChartType(type);

        if (type == ChartView.TYPE_BAR) {
            chartTitle.setText("نمودار ستونی");
        } else if (type == ChartView.TYPE_LINE) {
            chartTitle.setText("نمودار خطی");
        } else {
            chartTitle.setText("نمودار دایره‌ای");
        }
    }
}
