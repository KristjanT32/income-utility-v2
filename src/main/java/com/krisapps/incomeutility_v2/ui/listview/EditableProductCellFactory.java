package com.krisapps.incomeutility_v2.ui.listview;

import com.krisapps.incomeutility_v2.types.pricer.Product;
import com.krisapps.incomeutility_v2.ui.listview.cell.EditableProductCell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class EditableProductCellFactory implements Callback<ListView<Product>, ListCell<Product>> {
    private final BiConsumer<Integer, Product> onItemDataChange;
    private final Consumer<Product> onItemDeleteRequest;

    public EditableProductCellFactory(BiConsumer<Integer, Product> onItemDataChange, Consumer<Product> onItemDeleteRequest) {
        this.onItemDataChange = onItemDataChange;
        this.onItemDeleteRequest = onItemDeleteRequest;
    }

    @Override
    public ListCell<Product> call(ListView<Product> param) {
        return new EditableProductCell(onItemDataChange, onItemDeleteRequest);
    }
}
