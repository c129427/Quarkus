package br.com.lza;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.common.QuarkusTestResource;

@QuarkusTest
@QuarkusTestResource(IfxTestSchemaResource.class)
class GestaoApiTest extends GestaoApiTestBase {
}
