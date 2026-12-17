package com.example.basketly.ui.grocery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.basketly.R;
import com.example.basketly.data.Category;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.GroceryItem;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/** Material dialog with TextInputLayouts for name, quantity and price (plus category when needed). */
public final class AddItemDialog {

    public interface OnItemAdded {
        void onItemAdded(GroceryItem item);
    }

    private AddItemDialog() {
    }

    /**
     * @param fixedCategory when not null the item goes into this category and the picker is hidden.
     */
    public static void show(Context context, @Nullable Category fixedCategory, OnItemAdded callback) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_item, null, false);
        TextInputLayout nameLayout = view.findViewById(R.id.input_name_layout);
        TextInputLayout quantityLayout = view.findViewById(R.id.input_quantity_layout);
        TextInputLayout priceLayout = view.findViewById(R.id.input_price_layout);
        TextInputLayout categoryLayout = view.findViewById(R.id.input_category_layout);
        TextInputEditText name = view.findViewById(R.id.input_name);
        TextInputEditText quantity = view.findViewById(R.id.input_quantity);
        TextInputEditText price = view.findViewById(R.id.input_price);
        AutoCompleteTextView categoryInput = view.findViewById(R.id.input_category);
        TextView subtitle = view.findViewById(R.id.dialog_subtitle);

        final Category[] chosen = {fixedCategory != null ? fixedCategory : Category.VEGETABLES};

        if (fixedCategory != null) {
            categoryLayout.setVisibility(View.GONE);
            subtitle.setText(context.getString(R.string.add_item_subtitle_category,
                    context.getString(fixedCategory.nameRes)));
        } else {
            Category[] all = Category.values();
            String[] names = new String[all.length];
            for (int i = 0; i < all.length; i++) names[i] = context.getString(all[i].nameRes);
            categoryInput.setAdapter(new ArrayAdapter<>(context, R.layout.item_dropdown, names));
            categoryInput.setText(names[0], false);
            categoryLayout.setStartIconDrawable(all[0].iconRes);
            categoryInput.setOnItemClickListener((parent, v, position, id) -> {
                chosen[0] = all[position];
                categoryLayout.setStartIconDrawable(all[position].iconRes);
            });
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_add, null) // click handled below so we can validate
                .create();

        dialog.setOnShowListener(d -> {
            name.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String n = text(name);
                String q = text(quantity);
                Double p = parsePrice(text(price));

                nameLayout.setError(n.isEmpty() ? context.getString(R.string.error_name_required) : null);
                quantityLayout.setError(q.isEmpty() ? context.getString(R.string.error_quantity_required) : null);
                priceLayout.setError(p == null ? context.getString(R.string.error_price_invalid) : null);
                if (n.isEmpty() || q.isEmpty() || p == null) return;

                String niceName = n.substring(0, 1).toUpperCase(Locale.getDefault()) + n.substring(1);
                GroceryItem item = DataRepository.get().addItem(niceName, chosen[0], q, p);
                dialog.dismiss();
                callback.onItemAdded(item);
            });
        });
        dialog.show();
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    @Nullable
    private static Double parsePrice(String raw) {
        try {
            double value = Double.parseDouble(raw.replace(',', '.'));
            return value >= 0 && value < 100000 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
