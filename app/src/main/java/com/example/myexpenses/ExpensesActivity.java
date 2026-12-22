package com.example.myexpenses;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExpensesActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra("category_id", -1);
        String categoryName = getIntent().getStringExtra("category_name");
        setTitle(categoryName);

        db = ExpenseDatabase.getDatabase(this);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etAmount = findViewById(R.id.etAmount);
        Button btnAdd = findViewById(R.id.btnAddExpense);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewExpenses);

        adapter = new ExpenseAdapter(expense -> {
            new AlertDialog.Builder(this)
                    .setTitle("حذف المصروف")
                    .setMessage("هل تريد حذف \"" + expense.title + "\"؟")
                    .setPositiveButton("حذف", (dialog, which) ->
                            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                                    db.expenseDao().delete(expense)))
                    .setNegativeButton("إلغاء", null)
                    .show();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        db.expenseDao().getByCategory(categoryId).observe(this, expenses ->
                adapter.setExpenses(expenses));

        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "أكمل الحقول", Toast.LENGTH_SHORT).show();
                return;
            }
            double amount = Double.parseDouble(amountStr);
            long now = System.currentTimeMillis();
            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                    db.expenseDao().insert(new Expense(categoryId, title, amount, now)));
            etTitle.setText("");
            etAmount.setText("");
        });
    }
}