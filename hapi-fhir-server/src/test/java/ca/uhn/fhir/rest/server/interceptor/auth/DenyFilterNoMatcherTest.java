package ca.uhn.fhir.rest.server.interceptor.auth;

import ca.uhn.fhir.model.primitive.IdDt;
import ca.uhn.fhir.rest.api.RestOperationTypeEnum;
import ca.uhn.fhir.rest.api.server.RequestDetails;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;

/**
 * Reproduksi: rule DENY + withFilter, matcher TIDAK di-set (default null).
 * Ekspektasi fail-closed: matchesOutput() == true (deny tetap jalan).
 * Realita kode saat ini: matchesOutput() == false (deny hilang) -> test GAGAL.
 */
@MockitoSettings
class DenyFilterNoMatcherTest {

    private static final Logger ourLog = LoggerFactory.getLogger(DenyFilterNoMatcherTest.class);

    FhirQueryRuleTester myTester = new FhirQueryRuleTester("code=foo");

    @Mock IBaseResource myObservation;
    @Mock RequestDetails myRequestDetails;
    @Mock IRuleApplier myRuleApplier;

    @Test
    void denyRule_withFilter_noMatcher_shouldStillDeny() {
        lenient().when(myRuleApplier.getSearchParamMatcher()).thenReturn(null);
        lenient().when(myRuleApplier.getTroubleshootingLog()).thenReturn(ourLog);
        lenient().when(myObservation.fhirType()).thenReturn("Observation");

        IAuthRuleTester.RuleTestRequest request = new IAuthRuleTester.RuleTestRequest(
                PolicyEnum.DENY,
                RestOperationTypeEnum.SEARCH_TYPE,
                myRequestDetails,
                new IdDt("Observation/1"),
                myObservation,
                myRuleApplier);

        boolean matches = myTester.matchesOutput(request);

        assertTrue(matches,
            "BUG TERBUKTI: DENY + withFilter tanpa matcher = abstain (deny hilang, fail-open)");
    }
}
