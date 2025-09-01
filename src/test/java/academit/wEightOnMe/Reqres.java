package academit.wEightOnMe;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

public class Reqres {
    @Test
    public void getSingleResource() {
        ValidatableResponse response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .when()
                .get("https://reqres.in/api/unknown/3")
                .then()
                .statusCode(200).and().contentType(ContentType.JSON)
                .body("data.id", equalTo(3));
        response.extract().body().jsonPath().prettyPrint();
    }

    @Test
    public void getListUsersWithMapAndDelay() {
        Map<String, String> params = new HashMap<>();
        params.put("page", "9999");
        params.put("delay", "5");

        JsonPath response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .queryParams(params)
                .get("https://reqres.in/api/users")
                .jsonPath();
        response.prettyPrint();

        List<Object> usersList = response.getList("data");
        Assertions.assertEquals(9999, response.getInt("page"));
        Assertions.assertEquals(0, usersList.size());
    }

    @Test
    public void postInvalidRegister() {
        Map<String, String> body = new HashMap<>();
        body.put("password", "l4d1e$Man217");

        Response response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("https://reqres.in/api/register")
                .andReturn();
        response.prettyPrint();

        int statusCode = response.getStatusCode();
        Assertions.assertEquals(400, statusCode);

        String stringMessage = response.jsonPath().get("error");
        Assertions.assertEquals("Missing email or username", stringMessage);
    }

    @Test
    public void getSingleResourceNotFound() {
        ValidatableResponse response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .when()
                .get("https://reqres.in/api/unknown/322")
                .then()
                .statusCode(404);
        String bodyReqres = response.extract().asString();
        Assertions.assertEquals("{}", bodyReqres);
        System.out.println("Response body: \n" + response.extract().asPrettyString());
    }

    @Test
    public void getListResource() {
        JsonPath response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown")
                .jsonPath();
        response.prettyPrint();

        int id = 1;
        int perPage = response.get("per_page");
        List<Object> usersList = response.getList("data");

        if (perPage == usersList.size()) {
            for (int i = 0; i < usersList.size(); ++i) {
                Assertions.assertEquals(id, response.getInt("data[" + i + "].id"));
                ++id;
            }
        } else {
            Assertions.fail();
        }
    }
}
