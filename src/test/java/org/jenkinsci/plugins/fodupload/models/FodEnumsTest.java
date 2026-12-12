package org.jenkinsci.plugins.fodupload.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FodEnumsTest {

    @Test
    public void subscriptionOnlyFallsBackToSingleScan() {
        assertEquals(
                FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference(
                        FodEnums.EntitlementPreferenceType.SubscriptionOnly.getValue()));
    }

    @Test
    public void singleScanOnlyFallsBackToSubscription() {
        assertEquals(
                FodEnums.EntitlementPreferenceType.SingleScanFirstThenSubscription.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference(
                        FodEnums.EntitlementPreferenceType.SingleScanOnly.getValue()));
    }

    @Test
    public void singleScanFirstThenSubscriptionIsUnchanged() {
        assertEquals(
                FodEnums.EntitlementPreferenceType.SingleScanFirstThenSubscription.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference("SingleScanFirstThenSubscription"));
    }

    @Test
    public void subscriptionFirstThenSingleScanIsUnchanged() {
        assertEquals(
                FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference("SubscriptionFirstThenSingleScan"));
    }

    @Test
    public void nullOrBlankUsesFallbackOrdering() {
        assertEquals(
                FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference(null));
        assertEquals(
                FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue(),
                FodEnums.EntitlementPreferenceType.resolvePreference("  "));
    }

    @Test
    public void unknownPreferencesPassThrough() {
        assertEquals("SomethingElse", FodEnums.EntitlementPreferenceType.resolvePreference("SomethingElse"));
    }
}
