package de.symeda.sormas.ui.caze;

import static de.symeda.sormas.ui.utils.CssStyles.H3;
import static de.symeda.sormas.ui.utils.CssStyles.VSPACE_3;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;


import java.util.Arrays;
import java.util.Collections;

import com.vaadin.ui.Label;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.TextArea;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.sample.FinalClassification;
import de.symeda.sormas.api.utils.YesNo;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.FieldAccessHelper;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;
import de.symeda.sormas.ui.utils.VaadinUiUtil;
import de.symeda.sormas.ui.utils.ViewMode;

public class CaseFinalClassificationForm extends AbstractEditForm<CaseDataDto> {

    private static final long serialVersionUID = 1L;

    private static final String FINAL_CLASSIFICATION_HEADING_LOC = "finalClassificationHeadingLoc";

    private static final String HTML_LAYOUT =
            loc(FINAL_CLASSIFICATION_HEADING_LOC) +
                    fluidRowLocs(CaseDataDto.MEASLES_COMMUNITY_INVESTIGATION, "") +
                    fluidRowLocs(CaseDataDto.MEASLES_INVESTIGATION_RESULTS, "") +
                    fluidRowLocs(CaseDataDto.SOURCE_OF_INFECTION_IDENTIFIED, "") +
                    fluidRowLocs(CaseDataDto.FINAL_CLASSIFICATION, "");

    private ComboBox finalClassificationField;
    private FinalClassification previousFinalClassification;
    private boolean isInitializing = true;

    public CaseFinalClassificationForm(Disease disease, ViewMode viewMode, boolean isPseudonymized, boolean inJurisdiction) {
        super(
                CaseDataDto.class,
                CaseDataDto.I18N_PREFIX,
                false,
                FieldVisibilityCheckers.withDisease(disease),
                FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized));
        addFields();
    }

    @Override
    public void setValue(CaseDataDto newFieldValue) throws com.vaadin.v7.data.Property.ReadOnlyException, com.vaadin.v7.data.util.converter.Converter.ConversionException {
        isInitializing = true;
        try {
            super.setValue(newFieldValue);
        } finally {
            isInitializing = false;
        }
    }

    @Override
    protected void addFields() {
        Label heading = new Label(I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, "finalClassificationHeading"));
        heading.addStyleName(H3);
        heading.addStyleName(VSPACE_3);
        getContent().addComponent(heading, FINAL_CLASSIFICATION_HEADING_LOC);

        addField(CaseDataDto.MEASLES_COMMUNITY_INVESTIGATION, NullableOptionGroup.class);
        TextArea investigationResults = addField(CaseDataDto.MEASLES_INVESTIGATION_RESULTS, TextArea.class);
        investigationResults.setRows(4);
        addField(CaseDataDto.SOURCE_OF_INFECTION_IDENTIFIED, NullableOptionGroup.class);

        FieldHelper.setVisibleWhen(
                getFieldGroup(),
                CaseDataDto.MEASLES_INVESTIGATION_RESULTS,
                CaseDataDto.MEASLES_COMMUNITY_INVESTIGATION,
                Collections.singletonList(YesNo.YES),
                true);

        finalClassificationField = addField(CaseDataDto.FINAL_CLASSIFICATION, ComboBox.class);
        finalClassificationField.setNullSelectionAllowed(true);
        FieldHelper.updateEnumData(
                finalClassificationField,
                Arrays.asList(
                        FinalClassification.LAB_CONFIRMED,
                        FinalClassification.CONFIRMED_BY_EPIDEMIOLOGICAL_LINKAGE,
                        FinalClassification.CLINICAL,
                        FinalClassification.DISCARDED,
                        FinalClassification.PENDING_LAB_RESULTS));

        finalClassificationField.addValueChangeListener(event -> {
            if (isInitializing) {
                return;
            }
            FinalClassification selectedValue = (FinalClassification) event.getProperty().getValue();
            if (selectedValue != FinalClassification.LAB_CONFIRMED
                    && selectedValue != FinalClassification.CONFIRMED_BY_EPIDEMIOLOGICAL_LINKAGE) {
                return;
            }
            CaseDataDto caseDataDto = getValue();
            previousFinalClassification = caseDataDto != null ? caseDataDto.getFinalClassification() : null;
            VaadinUiUtil.showConfirmationPopup(
                    "",
                    new Label("The final classification of the case selected will set the case classification to confirmed. Do you want to proceed?"),
                    "Yes",
                    "No",
                    640,
                    confirmed -> {
                        if (confirmed) {
                            CaseDataDto dto = getValue();
                            if (dto != null) {
                                dto.setCaseClassification(CaseClassification.CONFIRMED);
                            }
                        } else {
                            finalClassificationField.setValue(previousFinalClassification);
                        }
                        return confirmed;
                    });
        });
    }

    @Override
    protected String createHtmlLayout() {
        return HTML_LAYOUT;
    }
}