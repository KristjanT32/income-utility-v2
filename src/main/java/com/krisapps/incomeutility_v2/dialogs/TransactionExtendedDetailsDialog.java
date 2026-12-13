package com.krisapps.incomeutility_v2.dialogs;

import com.krisapps.incomeutility_v2.types.data.ItemizableItem;
import com.krisapps.incomeutility_v2.types.fiscal.Account;
import com.krisapps.incomeutility_v2.types.fiscal.CurrencyConfig;
import com.krisapps.incomeutility_v2.types.fiscal.Transaction;
import com.krisapps.incomeutility_v2.types.fiscal.cashew.CashewTransaction;
import com.krisapps.incomeutility_v2.types.transaction.TransactionCategory;
import com.krisapps.incomeutility_v2.types.transaction.TransactionType;
import com.krisapps.incomeutility_v2.ui.listview.ItemizeItemCellFactory;
import com.krisapps.incomeutility_v2.util.DataManager;
import com.krisapps.incomeutility_v2.util.Formatting;
import com.krisapps.incomeutility_v2.util.PopupManager;
import com.krisapps.incomeutility_v2.util.services.TransactionService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.Optional;

public class TransactionExtendedDetailsDialog extends IncomeUtilityDialog<Void> {

    private final String WITHDRAWAL_ICON = "fltrmz-presence-dnd-10";
    private final String DEPOSIT_ICON = "fltral-add-circle-24";
    private final String TRANSFER_ICON = "fltral-arrow-swap-24";
    private final DataManager dataManager = DataManager.getInstance();
    private final TransactionService transactions = TransactionService.getInstance();

    @FXML
    private VBox rootPane;
    @FXML
    private Label typeLabel;
    @FXML
    private Label datetimeLabel;
    @FXML
    private Label amountLabel;
    @FXML
    private Label accountLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label commentLabel;
    @FXML
    private Label transferFromLabel;
    @FXML
    private Label transferToLabel;
    @FXML
    private ScrollPane transferPanel;
    @FXML
    private FontIcon typeIcon;

    @FXML
    private Label idLabel;

    @FXML
    private Label databaseIdLabel;

    @FXML
    private Label cashewIdLabel;

    @FXML
    private VBox pairedInfoBox;

    @FXML
    private Label pairedIdLabel;

    @FXML
    private Button itemizeButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private TitledPane itemizedBreakdownPanel;

    @FXML
    private ListView<ItemizableItem> transactionItemsList;

    private final Transaction transaction;

    public TransactionExtendedDetailsDialog(Transaction t, Account selectedAccount, boolean isReadOnly) {
        super("transaction-details-more.fxml", "Transaction details (extended)", "transaction_96.png");
        this.transaction = t;

        ButtonType cancelButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(cancelButton);
        getDialogPane().setMaxWidth(450);

        itemizeButton.managedProperty().bind(itemizeButton.visibleProperty());
        editButton.managedProperty().bind(editButton.visibleProperty());
        deleteButton.managedProperty().bind(deleteButton.visibleProperty());

        itemizeButton.setOnAction((ev) -> {
            ItemizeTransactionDialog dialog = new ItemizeTransactionDialog(transaction, transactions.getTransactionItems(transaction));
            Optional<ArrayList<ItemizableItem>> response = dialog.showAndWait();
            response.ifPresent(items -> {
                dataManager.updateTransactionItems(transaction.getDatabaseId(), items);
                transactionItemsList.getItems().setAll(dataManager.getTransactionItems(transaction.getDatabaseId()));
            });
        });

        editButton.setOnAction((ev) -> {
            EditTransactionDialog editDialog = new EditTransactionDialog(transaction, selectedAccount);
            Optional<Transaction> updated = editDialog.showAndWait();
            updated.ifPresent(value -> {
                DataManager.getInstance().updateTransaction(value.getId(), value);
                close();
            });
        });

        deleteButton.setOnAction((ev) -> {
            PopupManager.showConfirmation("Delete transaction?",
                    "Are you sure you wish to delete this transaction? This cannot be reverted later.",
                    new ButtonType("Yes, delete", ButtonBar.ButtonData.APPLY),
                    new ButtonType("No, cancel", ButtonBar.ButtonData.CANCEL_CLOSE)
            ).ifPresent(response -> {
                if (response.getButtonData() == ButtonBar.ButtonData.APPLY) {
                    dataManager.deleteTransaction(transaction.getId());
                    close();
                }
            });
        });

        if (isReadOnly) {
            editButton.setVisible(false);
            deleteButton.setVisible(false);
        }


        transferPanel.managedProperty().bindBidirectional(transferPanel.visibleProperty());
        amountLabel.managedProperty().bindBidirectional(amountLabel.visibleProperty());
        pairedInfoBox.managedProperty().bind(pairedInfoBox.visibleProperty());
        itemizedBreakdownPanel.managedProperty().bindBidirectional(itemizedBreakdownPanel.visibleProperty());
        transactionItemsList.setCellFactory(new ItemizeItemCellFactory(selectedAccount.getCurrencyConfig(), (_, _) -> {
        }, _ -> {
        }, true));

        updateUI();
    }

    private void updateUI() {
        typeLabel.setText(transaction.getType().getDisplayName());
        typeLabel.getStyleClass().removeAll("flair-withdrawal", "flair-deposit", "flair-transfer");
        switch (transaction.getType()) {
            case DEPOSIT -> {
                typeIcon.setIconLiteral(DEPOSIT_ICON);
                typeLabel.getStyleClass().add("flair-deposit");
            }
            case WITHDRAWAL -> {
                typeIcon.setIconLiteral(WITHDRAWAL_ICON);
                typeLabel.getStyleClass().add("flair-withdrawal");
            }
            case TRANSFER -> {
                typeIcon.setIconLiteral(TRANSFER_ICON);
                typeLabel.getStyleClass().add("flair-transfer");
            }
        }

        if (transaction.getType().equals(TransactionType.TRANSFER)) {
            Optional<Account> from = dataManager.getAccount(transaction.getSourceAccountId());
            transferFromLabel.setText(from.isPresent() ? from.get().getName() : "Unknown account");

            Optional<Account> to = dataManager.getAccount(transaction.getTargetAccountId());
            transferToLabel.setText(to.isPresent() ? to.get().getName() : "Unknown account");

            Tooltip fromHint = new Tooltip(from.get().getName());
            Tooltip.install(transferFromLabel, fromHint);

            Tooltip toHint = new Tooltip(to.get().getName());
            Tooltip.install(transferToLabel, toHint);

            amountLabel.setText(Formatting.formatMoney(
                    transaction.getAbsoluteAmount(),
                    to.get().getCurrencyConfig()
            ));

            transferPanel.setVisible(true);
            accountLabel.setVisible(false);
            accountLabel.setManaged(false);
        } else {
            Optional<Account> acc = dataManager.getAccount(transaction.getTargetAccountId());
            accountLabel.setText(acc.isPresent() ? acc.get().getName() : "Unknown account");

            amountLabel.setText(
                    (transaction.getType().equals(TransactionType.WITHDRAWAL) ? "-" : transaction.getType().equals(TransactionType.DEPOSIT) ? "+" : "") +
                            Formatting.formatMoney(
                                    transaction.getAbsoluteAmount(),
                                    acc.isPresent() ? acc.get().getCurrencyConfig() : CurrencyConfig.DEFAULT
                            ));

            transferPanel.setVisible(false);
            accountLabel.setVisible(true);
            accountLabel.setManaged(true);
        }

        datetimeLabel.setText(Formatting.formatLocalDate(transaction.getTimestamp().toLocalDate()) + " • " + Formatting.formatLocalTime(transaction.getTimestamp().toLocalTime()));
        commentLabel.setText(transaction.getComment().isEmpty() ? "No comments added." : transaction.getComment());
        categoryLabel.setText(transaction.getCategory().equals(TransactionCategory.CUSTOM) ? transaction.getCustomCategory() : Formatting.humanize(transaction.getCategory().name()));

        try {
            CashewTransaction asCashew = ((CashewTransaction) transaction);
            cashewIdLabel.setText("Cashew UUID: " + asCashew.getCashewTransactionId());
            pairedInfoBox.setVisible(asCashew.hasPairedTransaction());
            pairedIdLabel.setText("UUID: " + asCashew.getCashewPairedTransactionId());
        } catch (ClassCastException e) {
            cashewIdLabel.setVisible(false);
            pairedInfoBox.setVisible(false);
        }

        idLabel.setText("Local UUID: " + transaction.getId().toString());
        databaseIdLabel.setText("Database ID: " + transaction.getDatabaseId());

        if (transactions.isItemized(transaction)) {
            transactionItemsList.getItems().setAll(transactions.getTransactionItems(transaction));
            itemizedBreakdownPanel.setVisible(true);
        } else {
            itemizedBreakdownPanel.setVisible(false);
        }
    }
}
