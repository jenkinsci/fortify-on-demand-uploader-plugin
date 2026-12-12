package org.jenkinsci.plugins.fodupload.controllers;

import okhttp3.HttpUrl;
import org.jenkinsci.plugins.fodupload.models.BsiToken;
import org.jenkinsci.plugins.fodupload.models.FodEnums;
import org.jenkinsci.plugins.fodupload.models.SastJobModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class StaticScanControllerTest {

    @Test
    public void buildBsiRequestResolvesEntitlementPreference() throws Exception {
        assertEntitlementPreferenceSent("SubscriptionOnly", FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue());
        assertEntitlementPreferenceSent("SingleScanOnly", FodEnums.EntitlementPreferenceType.SingleScanFirstThenSubscription.getValue());
        assertEntitlementPreferenceSent("SingleScanFirstThenSubscription", FodEnums.EntitlementPreferenceType.SingleScanFirstThenSubscription.getValue());
        assertEntitlementPreferenceSent("SubscriptionFirstThenSingleScan", FodEnums.EntitlementPreferenceType.SubscriptionFirstThenSingleScan.getValue());
    }

    private static void assertEntitlementPreferenceSent(String configured, String expected) throws Exception {
        SastJobModel model = new SastJobModel(
                null, "bsi-token", false, configured, null, "RemediationScanIfAvailable", null, null, null, null, null, null,
                null, false, null, null, null, null, null, null, Boolean.FALSE, null, null, null, null, null, null, null,
                Boolean.FALSE, null, null, null, null, null, null, null, null, Boolean.FALSE);

        BsiToken bsiToken = new BsiToken();
        bsiToken.setReleaseId(1);
        Field bsiTokenCache = SastJobModel.class.getDeclaredField("bsiTokenCache");
        bsiTokenCache.setAccessible(true);
        bsiTokenCache.set(model, bsiToken);

        StaticScanController controller = new StaticScanController(null, null, null);
        HttpUrl.Builder builder = HttpUrl.parse("https://example.com").newBuilder();

        Method buildBsiRequest = StaticScanController.class.getDeclaredMethod("buildBsiRequest", HttpUrl.Builder.class, SastJobModel.class);
        buildBsiRequest.setAccessible(true);
        buildBsiRequest.invoke(controller, builder, model);

        HttpUrl url = builder.build();
        assertEquals(expected, url.queryParameter("entitlementPreferenceType"));
    }
}
