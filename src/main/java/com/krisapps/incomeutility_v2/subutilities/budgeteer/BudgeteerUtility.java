package com.krisapps.incomeutility_v2.subutilities.budgeteer;

import com.krisapps.incomeutility_v2.subutilities.SubUtility;
import com.krisapps.incomeutility_v2.subutilities.SubUtilityType;

public class BudgeteerUtility extends SubUtility {
    public BudgeteerUtility() {
        super(SubUtilityType.BUDGETEER, "layouts/windows/budgeteer.fxml", "budgeteer_96.png", new BudgeteerController(), 1100, 720, true);
    }
}
