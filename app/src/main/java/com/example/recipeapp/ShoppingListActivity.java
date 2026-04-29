package com.example.recipeapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ShoppingListActivity extends AppCompatActivity {

    private LinearLayout llShoppingItemsList;
    private TextInputEditText etNewItem;
    private MaterialButton btnAddItem;
    private TextView tvItemsCount;

    private SharedPreferences sharedPref;
    private static final String PREF_NAME = "shopping_list";
    private static final String PREF_KEY = "items";
    private Gson gson;
    private List<ShoppingItemData> items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_list);

        sharedPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        gson = new Gson();
        items = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbarShoppingList);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        llShoppingItemsList = findViewById(R.id.llShoppingItemsList);
        etNewItem = findViewById(R.id.etNewItem);
        btnAddItem = findViewById(R.id.btnAddItem);
        tvItemsCount = findViewById(R.id.tvItemsCount);

        loadItemsFromStorage();

        btnAddItem.setOnClickListener(v -> addNewItem());
        etNewItem.setOnEditorActionListener((v, actionId, event) -> {
            addNewItem();
            return true;
        });
    }

    private void loadItemsFromStorage() {
        String json = sharedPref.getString(PREF_KEY, null);

        if (json == null || json.isEmpty()) {
            addDefaultItems();
            saveItemsToStorage();
        } else {
            Type type = new TypeToken<List<ShoppingItemData>>(){}.getType();
            items = gson.fromJson(json, type);

            if (items != null && !items.isEmpty()) {
                for (ShoppingItemData item : items) {
                    displayShoppingItem(item.getText(), item.isChecked());
                }
            }
        }
    }

    private void saveItemsToStorage() {
        String json = gson.toJson(items);
        sharedPref.edit().putString(PREF_KEY, json).apply();
    }

    private void addDefaultItems() {
        items.clear();
        items.add(new ShoppingItemData("500g de farine", true));
        items.add(new ShoppingItemData("3 œufs frais", false));
        items.add(new ShoppingItemData("200ml de lait végétal", false));
        items.add(new ShoppingItemData("250g de beurre", false));
        items.add(new ShoppingItemData("1 sachet de levure", false));

        for (ShoppingItemData item : items) {
            displayShoppingItem(item.getText(), item.isChecked());
        }
    }

    private void addNewItem() {
        String itemText = etNewItem.getText() != null
                ? etNewItem.getText().toString().trim() : "";

        if (!itemText.isEmpty()) {
            ShoppingItemData newItem = new ShoppingItemData(itemText, false);
            items.add(newItem);

            displayShoppingItem(itemText, false);
            saveItemsToStorage();

            etNewItem.setText("");
            Toast.makeText(this, "✓ Article ajouté", Toast.LENGTH_SHORT).show();
        } else {
            etNewItem.setError("Entrez un article");
            etNewItem.requestFocus();
        }
    }

    private void displayShoppingItem(String text, boolean checked) {
        View itemView = LayoutInflater.from(this)
                .inflate(R.layout.item_shopping_item, llShoppingItemsList, false);

        CheckBox cbShoppingItem = itemView.findViewById(R.id.cbShoppingItem);
        MaterialButton btnDeleteItem = itemView.findViewById(R.id.btnDeleteItem);

        cbShoppingItem.setText(text);
        cbShoppingItem.setChecked(checked);

        cbShoppingItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            for (ShoppingItemData item : items) {
                if (item.getText().equals(text)) {
                    item.setChecked(isChecked);
                    break;
                }
            }
            saveItemsToStorage();
        });

        btnDeleteItem.setOnClickListener(v ->
                showDeleteDialog(text, itemView)
        );

        cbShoppingItem.setOnLongClickListener(v -> {
            showDeleteDialog(text, itemView);
            return true;
        });

        llShoppingItemsList.addView(itemView);
        updateCount();
    }

    private void showDeleteDialog(String text, View itemView) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ?")
                .setMessage("Voulez-vous supprimer \"" + text + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    // ✅ API 23 compatible
                    for (int i = 0; i < items.size(); i++) {
                        if (items.get(i).getText().equals(text)) {
                            items.remove(i);
                            break;
                        }
                    }

                    saveItemsToStorage();
                    llShoppingItemsList.removeView(itemView);
                    updateCount();
                    Toast.makeText(this, "Article supprimé", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateCount() {
        int count = llShoppingItemsList.getChildCount();
        String message = count + " article" + (count > 1 ? "s" : "") + " dans la liste";
        tvItemsCount.setText(message);
    }

    public static class ShoppingItemData {
        private String text;
        private boolean checked;

        public ShoppingItemData(String text, boolean checked) {
            this.text = text;
            this.checked = checked;
        }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public boolean isChecked() { return checked; }
        public void setChecked(boolean checked) { this.checked = checked; }
    }
}