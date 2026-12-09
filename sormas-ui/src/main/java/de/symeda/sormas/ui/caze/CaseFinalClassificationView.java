package de.symeda.sormas.ui.caze;

import de.symeda.sormas.ui.ControllerProvider;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent;

public class CaseFinalClassificationView extends AbstractCaseView {

    private static final long serialVersionUID = -1L;

    public static final String VIEW_NAME = ROOT_VIEW_NAME + "/finalClassification";

    public CaseFinalClassificationView() {
        super(VIEW_NAME, true);
    }

    @Override
    protected void initView(String params) {
        CommitDiscardWrapperComponent<CaseFinalClassificationForm> component =
                ControllerProvider.getCaseController().getFinalClassificationEditComponent(getCaseRef().getUuid(), getViewMode());
        setSubComponent(component);
        setEditPermission(component);
    }
}