package br.com.lza;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.quarkus.test.common.QuarkusTestResource;

@QuarkusIntegrationTest
@QuarkusTestResource(IfxTestSchemaResource.class)
class GestaoApiIT extends GestaoApiTestBase {
}
