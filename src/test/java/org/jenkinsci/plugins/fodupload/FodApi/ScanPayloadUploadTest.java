package org.jenkinsci.plugins.fodupload.FodApi;

import hudson.FilePath;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.jenkinsci.plugins.fodupload.models.SastJobModel;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ScanPayloadUploadTest {

    @Test
    public void detectsAssessmentTypeAndEntitlementNotFound() {
        assertTrue(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "Assessment Type and Entitlement was not found"));
    }

    @Test
    public void matchingIsCaseInsensitiveAndFindsSubstrings() {
        assertTrue(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "Error: assessment type and entitlement was not found for this release."));
    }

    @Test
    public void matchesJsonErrorBodies() {
        assertTrue(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "{\"errors\":[{\"errorCode\":1234,\"message\":\"Assessment Type and Entitlement was not found\"}]}"));
    }

    @Test
    public void doesNotMatchUnrelatedErrors() {
        assertFalse(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(null));
        assertFalse(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(""));
        assertFalse(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "Can not start scan another scan is in progress"));
        assertFalse(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "Assessment Type was not found"));
        assertFalse(ScanPayloadUploadImpl.isAssessmentTypeAndEntitlementNotFound(
                "Entitlement was not found"));
    }

    @Test
    public void helpExplainsChecksWithoutDashes() {
        String help = ScanPayloadUploadImpl.getAssessmentTypeAndEntitlementNotFoundHelp();

        assertTrue(help.contains("Assessment Type"));
        assertTrue(help.contains("Entitlement"));
        assertTrue(help.contains("Single Scan"));
        assertTrue(help.contains("Subscription"));
        assertTrue(help.contains("SingleScanFirstThenSubscription"));
        assertTrue(help.contains("SubscriptionFirstThenSingleScan"));
        assertFalse(help.contains("\u2014"));
        assertFalse(help.contains("\u2013"));
    }

    @Test
    public void printsAdditionalChecksForAssessmentTypeAndEntitlementNotFound() throws Exception {
        checkAdditionalChecksPrintedForErrorBody("{\"errors\":[{\"errorCode\":1234,\"message\":\"Assessment Type and Entitlement was not found\"}]}");
    }

    @Test
    public void printsAdditionalChecksForPlainTextAssessmentTypeAndEntitlementNotFound() throws Exception {
        checkAdditionalChecksPrintedForErrorBody("Assessment Type and Entitlement was not found");
    }

    private static void checkAdditionalChecksPrintedForErrorBody(String errorBody) throws Exception {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> new Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(400)
                        .message("Bad Request")
                        .body(ResponseBody.create(MediaType.parse("application/json"), errorBody))
                        .build())
                .build();

        File payload = File.createTempFile("fod-payload", ".zip");
        payload.deleteOnExit();
        try (FileOutputStream outputStream = new FileOutputStream(payload)) {
            outputStream.write(new byte[]{1});
        }

        SastJobModel model = new SastJobModel(
                null, null, false, null, null, null, null, null, null, null, null, null, null, false,
                null, null, null, null, null, null, Boolean.FALSE, null, null, null, null, null, null, null,
                Boolean.FALSE, null, null, null, null, null, null, null, null, Boolean.FALSE);
        model.setPayload(new FilePath(payload));

        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, "UTF-8");

        ScanPayloadUploadImpl.performUpload(
                model,
                "correlation-id",
                "http://example.com/api/v3/releases/1/static-scans/start-scan-advanced?bsiToken=x",
                "token",
                client,
                log);

        String output = new String(logBytes.toByteArray(), "UTF-8");
        assertTrue(output.contains("Assessment Type and Entitlement was not found"));
        assertTrue(output.contains(ScanPayloadUploadImpl.getAssessmentTypeAndEntitlementNotFoundHelp()));
    }
}
