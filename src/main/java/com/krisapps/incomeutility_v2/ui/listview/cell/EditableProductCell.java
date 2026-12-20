package com.krisapps.incomeutility_v2.ui.listview.cell;

import com.krisapps.incomeutility_v2.IncomeUtilityApplication;
import com.krisapps.incomeutility_v2.types.pricer.Product;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class EditableProductCell extends ListCell<Product> {

    @FXML
    private final VBox rootPane;

    @FXML
    private Label spinnerLabel;

    @FXML
    private TextField nameField;

    @FXML
    private TextField priceField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField smallestUnitField;

    @FXML
    private TextField singularUnitField;

    @FXML
    private TextField pluralUnitField;

    @FXML
    private Spinner<Double> durationSpinner;

    @FXML
    private Button deleteButton;

    private final BiConsumer<Integer, Product> onItemDataChange;
    private final Consumer<Product> onItemDeleteRequest;

    BooleanBinding isInFocus;

    public EditableProductCell(BiConsumer<Integer, Product> onItemDataChange, Consumer<Product> onItemDeleteRequest) {
        try {
            FXMLLoader loader = new FXMLLoader(IncomeUtilityApplication.class.getResource("layouts/ui/import_product_entry_cell.fxml"));
            loader.setController(this);
            rootPane = loader.load();
            durationSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, Double.MAX_VALUE, 1, 0.5));

            this.onItemDataChange = onItemDataChange;
            this.onItemDeleteRequest = onItemDeleteRequest;
            this.isInFocus = nameField.focusedProperty()
                    .or(priceField.focusedProperty())
                    .or(quantityField.focusedProperty())
                    .or(smallestUnitField.focusedProperty())
                    .or(singularUnitField.focusedProperty())
                    .or(pluralUnitField.focusedProperty())
                    .or(durationSpinner.focusedProperty()
                    );

            isInFocus.addListener((obs, oldValue, hasFocus) -> {
                if (!hasFocus) {
                    commitChanges();
                }
            });

            deleteButton.setOnAction(_ -> {
                commitChanges();
                onItemDeleteRequest.accept(getItem());
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void commitChanges() {
        onItemDataChange.accept(getIndex(), new Product(
                getItem().id(),
                nameField.getText(),
                Double.parseDouble(priceField.getText()),
                durationSpinner.getValue(),
                Double.parseDouble(quantityField.getText()),
                Double.parseDouble(smallestUnitField.getText()),
                singularUnitField.getText(),
                pluralUnitField.getText()
        ));
    }

    @Override
    protected void updateItem(Product item, boolean empty) {
        super.updateItem(item, empty);

        if (item == null || empty) {
            setGraphic(null);
            setText(null);
        } else {
            setGraphic(rootPane);
            spinnerLabel.setStyle("-fx-text-fill: black");

            nameField.setText(item.name());
            priceField.setText(String.valueOf(item.price()));
            quantityField.setText(String.valueOf(item.quantity()));
            singularUnitField.setText(item.unitSingular());
            pluralUnitField.setText(item.unitPlural());
            smallestUnitField.setText(String.valueOf(item.smallestUnit()));
            durationSpinner.getValueFactory().setValue(item.durationOfUse());
            rootPane.prefWidthProperty().bind(getListView().widthProperty().subtract(40));
        }
    }
}
