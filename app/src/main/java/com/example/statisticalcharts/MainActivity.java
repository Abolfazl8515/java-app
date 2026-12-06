package com.example.statisticalcharts;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import android.app.Activity;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private EditText titleInput;
    private EditText valueInput;
    private ListView dataList;
    private TextView emptyText;
    private ArrayList<DataItem> items;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    private final DecimalFormat numberFormat = new DecimalFormat("0.##");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        titleInput = findViewById(R.id.titleInput);
        valueInput = findViewById(R.id.valueInput);
        dataList = findViewById(R.id.dataList);
        emptyText = findViewById(R.id.emptyText);

        valueInput.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);

        items = new ArrayList<>();
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_activated_1,
                new ArrayList<String>());
        dataList.setAdapter(adapter);
        dataList.setEmptyView(emptyText);
        dataList.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        dataList.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            dataList.setItemChecked(position, true);
        });

        Button addButton = findViewById(R.id.addButton);
        Button deleteButton = findViewById(R.id.deleteButton);
        Button chartsButton = findViewById(R.id.chartsButton);
        Button aboutButton = findViewById(R.id.aboutButton);

        addButton.setOnClickListener(v -> addData());
        deleteButton.setOnClickListener(v -> deleteSelectedData());
        chartsButton.setOnClickListener(v -> openCharts());
        aboutButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void addData() {
        String title = titleInput.getText().toString().trim();
        String rawValue = valueInput.getText().toString().trim()
                .replace(',', '.');

        if (title.isEmpty()) {
            titleInput.setError("عنوان داده را وارد کنید");
            titleInput.requestFocus();
            return;
        }

        if (rawValue.isEmpty()) {
            valueInput.setError("مقدار عددی را وارد کنید");
            valueInput.requestFocus();
            return;
        }

        final double value;
        try {
            value = Double.parseDouble(rawValue);
        } catch (NumberFormatException exception) {
            valueInput.setError("مقدار واردشده معتبر نیست");
            valueInput.requestFocus();
            return;
        }

        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            valueInput.setError("برای نمایش هر سه نمودار، مقدار باید مثبت باشد");
            valueInput.requestFocus();
            return;
        }

        items.add(new DataItem(title, value));
        refreshList();
        titleInput.setText("");
        valueInput.setText("");
        titleInput.requestFocus();
        Toast.makeText(this, "داده با موفقیت اضافه شد", Toast.LENGTH_SHORT).show();
    }

    private void deleteSelectedData() {
        if (selectedPosition < 0 || selectedPosition >= items.size()) {
            Toast.makeText(this, "ابتدا یک داده را از فهرست انتخاب کنید",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        items.remove(selectedPosition);
        selectedPosition = -1;
        dataList.clearChoices();
        refreshList();
    }

    private void refreshList() {
        ArrayList<String> rows = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            DataItem item = items.get(i);
            rows.add((i + 1) + ".  " + item.getTitle()
                    + "     |     " + numberFormat.format(item.getValue()));
        }
        adapter.clear();
        adapter.addAll(rows);
        adapter.notifyDataSetChanged();
    }

    private void openCharts() {
        if (items.size() < 2) {
            Toast.makeText(this, "برای رسم نمودار حداقل دو داده وارد کنید",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, ChartActivity.class);
        intent.putExtra(ChartActivity.EXTRA_ITEMS, items);
        startActivity(intent);
    }
}
