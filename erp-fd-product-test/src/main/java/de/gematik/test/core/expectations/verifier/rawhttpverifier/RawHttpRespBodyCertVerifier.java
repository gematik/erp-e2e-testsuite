/*
 * Copyright (Change Date see Readme), gematik GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * *******
 *
 * For additional notes and disclaimer from gematik and in case of changes by gematik find details in the "Readme" file.
 */

package de.gematik.test.core.expectations.verifier.rawhttpverifier;

import static java.text.MessageFormat.format;

import de.gematik.bbriccs.pki.PkiCertificatesEnvelop;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.core.expectations.verifier.VerificationStep;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.val;

@SuppressWarnings("java:S1452")
public class RawHttpRespBodyCertVerifier {

  private RawHttpRespBodyCertVerifier() {
    throw new AssertionError("do not instantiate!");
  }

  public static VerificationStep<PkiCertificatesEnvelop> bodyContainsAddRoots(
      Collection<X509Certificate> expected) {
    return bodyContainsCert(PkiCertificatesEnvelop::getAddRoots, expected, " add_roots");
  }

  public static VerificationStep<PkiCertificatesEnvelop> bodyContainsCaCerts(
      Collection<X509Certificate> expected) {
    return bodyContainsCert(PkiCertificatesEnvelop::getCaCerts, expected, "ca_cert");
  }

  private static VerificationStep<PkiCertificatesEnvelop> bodyContainsCert(
      Function<PkiCertificatesEnvelop, Set<X509Certificate>> certFunction,
      Collection<X509Certificate> expected,
      String objectUnderTest) {
    Predicate<PkiCertificatesEnvelop> predicate =
        body ->
            certFunction.apply(body).containsAll(expected)
                && expected.containsAll(certFunction.apply(body));

    val step =
        new VerificationStep.StepBuilder<PkiCertificatesEnvelop>(
            ErpAfos.A_24466.getRequirement(),
            format("Es ist im Body der Key: {0} enthalten", objectUnderTest));
    return step.predicate(predicate).accept();
  }
}
