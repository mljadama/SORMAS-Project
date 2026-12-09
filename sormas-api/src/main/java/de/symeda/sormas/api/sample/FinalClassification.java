package de.symeda.sormas.api.sample;

import de.symeda.sormas.api.i18n.I18nProperties;

public enum FinalClassification {

    LAB_CONFIRMED,
    CONFIRMED_BY_EPIDEMIOLOGICAL_LINKAGE,
    CLINICAL,
    DISCARDED,
    PENDING_LAB_RESULTS;

    @Override
    public String toString() {
        return I18nProperties.getEnumCaption(this);
    }
}