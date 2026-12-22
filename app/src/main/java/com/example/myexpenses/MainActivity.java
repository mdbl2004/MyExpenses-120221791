package com.example.myexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getDatabase(this);

        TextView tvGrandTotal = findViewById(R.id.tvGrandTotal);
        EditText etName = findViewById(R.id.etName);
        EditText etBudget = findViewById(R.id.etBudget);
        Button btnAdd = findViewById(R.id.btnAdd);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        adapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onClick(CategoryTotal category) {
                Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                intent.putExtra("category_id", category.id);
                intent.putExtra("category_name", category.name);
                startActivity(intent);
            }

            @Override
            public void onLongClick(CategoryTotal category) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("حذف التصنيف")
                        .setMessage("هل أنت متأكد من حذف \"" + category.name + "\"؟ سيتم حذف جميع مصاريفه أيضاً!")
                        .setPositiveButton("حذف", (dialog, which) -> {
                            Category toDelete = new Category(category.name, category.budget);
                            toDelete.id = category.id;
                            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                                    db.categoryDao().delete(toDelete));
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        db.categoryDao().getCategoriesWithTotal().observe(this, categories -> {
            adapter.setCategories(categories);
            double grandTotal = 0;
            for (CategoryTotal c : categories) {
                grandTotal += c.total;
            }
            setTitle("Total: " + grandTotal);
            tvGrandTotal.setText("Total: " + grandTotal);
        });

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String budgetStr = etBudget.getText().toString().trim();
            if (name.isEmpty() || budgetStr.isEmpty()) {
                Toast.makeText(this, "أكمل الحقول", Toast.LENGTH_SHORT).show();
                return;
            }
            double budget = Double.parseDouble(budgetStr);
            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                    db.categoryDao().insert(new Category(name, budget)));
            etName.setText("");
            etBudget.setText("");
        });
    }
}