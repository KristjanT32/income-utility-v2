package com.krisapps.incomeutility_v2.dialogs;

import com.krisapps.incomeutility_v2.types.pricer.Product;
import com.krisapps.incomeutility_v2.ui.listview.EditableProductCellFactory;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ImportProductsFromTransactionsDialog extends IncomeUtilityDialog<ArrayList<Product>> {

    @FXML
    private ListView<Product> productView;

    private final ArrayList<Product> output = new ArrayList<>();

    public ImportProductsFromTransactionsDialog(List<Product> initialProducts) {
        super("import-products.fxml", "Import products", "overview_96.png");

        getDialogPane().getButtonTypes().add(new ButtonType("Import", ButtonBar.ButtonData.APPLY));
        setResizable(true);

        Label l = new Label("No products left to import.");
        l.getStyleClass().add("medium-label");

        output.clear();
        output.addAll(initialProducts);

        productView.setPlaceholder(l);
        productView.setCellFactory(new EditableProductCellFactory((index, replacement) -> {
            // Replace old item with new item
            output.set(productView.getItems().indexOf(output.get(index)), replacement);
            refreshItems(output);
        }, product -> {
            output.remove(product);
            refreshItems(output);
        }));

        refreshItems(output);

        setResultConverter((response) -> {
            if (response.getButtonData() == ButtonBar.ButtonData.APPLY) {
                return output;
            } else {
                close();
                return new ArrayList<>();
            }
        });
    }

    private void refreshItems(ArrayList<Product> transactions) {
        productView.getItems().setAll(transactions);
        productView.getItems().sort(Comparator.comparing(Product::name));
    }
}
