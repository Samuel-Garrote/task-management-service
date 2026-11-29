package Maven.taskmaster_api_8;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

// Recorre la API con los filtros de seguridad activos y una base de datos real (H2)
@SpringBootTest
@AutoConfigureMockMvc
public class ApiSecurityTest {
  @Autowired
  private MockMvc mockMvc;

  private String ana;
  private String beto;
  private Integer anaProject;
  private Integer betoProject;
  private Integer anaTask;

  @BeforeEach
  void setUp() throws Exception {
    ana = newUserToken();
    beto = newUserToken();
    anaProject = createProject(ana);
    betoProject = createProject(beto);
    anaTask = id(call(HttpMethod.POST, "/tasks", ana, task("Task", anaProject)).andExpect(status().isOk()));
  }

  @Test
  void shouldReturn401WithoutToken() throws Exception {
    call(HttpMethod.GET, "/projects", null, null).andExpect(status().isUnauthorized());
  }

  @Test
  void shouldReturn401WithInvalidToken() throws Exception {
    call(HttpMethod.GET, "/projects", "abc.def.ghi", null).andExpect(status().isUnauthorized());
  }

  @Test
  void shouldReturn401WithWrongCredentials() throws Exception {
    call(HttpMethod.POST, "/auth/login", null, "{\"username\":\"nobody\",\"password\":\"whatever\"}")
        .andExpect(status().isUnauthorized());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "{\"username\":\"\",\"password\":\"\"}",
      "{\"username\":\"     \",\"password\":\"          \"}",
      "{\"username\":\"validname\"}",
      "{\"username\":\"validname\",\"password\":\"short\"}",
      "{malformed" })
  void shouldReturn400ForInvalidRegistration(String body) throws Exception {
    call(HttpMethod.POST, "/auth/register", null, body).andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400WhenPasswordExceedsBcryptLimit() throws Exception {
    call(HttpMethod.POST, "/auth/register", null, credentials("validname", "ñ".repeat(37)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn409ForDuplicatedUsername() throws Exception {
    String body = credentials(randomName(), "Password1");
    call(HttpMethod.POST, "/auth/register", null, body).andExpect(status().isOk());
    call(HttpMethod.POST, "/auth/register", null, body).andExpect(status().isConflict());
  }

  @Test
  void shouldListOnlyOwnProjects() throws Exception {
    call(HttpMethod.GET, "/projects", ana, null)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(anaProject));
  }

  @Test
  void shouldReturn400ForBlankProjectName() throws Exception {
    call(HttpMethod.POST, "/projects", ana, "{\"name\":\"   \"}").andExpect(status().isBadRequest());
  }

  @Test
  void shouldHideForeignResources() throws Exception {
    call(HttpMethod.GET, "/tasks/" + anaTask, beto, null).andExpect(status().isNotFound());
    call(HttpMethod.GET, "/tasks/project/" + anaProject, beto, null).andExpect(status().isNotFound());
    call(HttpMethod.POST, "/tasks", beto, task("Intruder", anaProject)).andExpect(status().isNotFound());
    call(HttpMethod.PUT, "/tasks/" + anaTask, beto, task("Intruder", betoProject)).andExpect(status().isNotFound());
    call(HttpMethod.DELETE, "/tasks/" + anaTask, beto, null).andExpect(status().isNotFound());
    call(HttpMethod.PUT, "/tasks/" + anaTask, ana, task("Moved", betoProject)).andExpect(status().isNotFound());

    call(HttpMethod.GET, "/tasks/" + anaTask, ana, null)
        .andExpect(jsonPath("$.title").value("Task"))
        .andExpect(jsonPath("$.projectId").value(anaProject));
  }

  @Test
  void shouldIgnoreIdWhenCreatingTask() throws Exception {
    String body = "{\"id\":" + anaTask + ",\"title\":\"New\",\"project\":{\"id\":" + anaProject + "}}";
    Integer created = id(call(HttpMethod.POST, "/tasks", ana, body).andExpect(status().isOk()));

    assertThat(created).isNotEqualTo(anaTask);
    call(HttpMethod.GET, "/tasks/" + anaTask, ana, null).andExpect(jsonPath("$.title").value("Task"));
  }

  @Test
  void shouldRequireProjectOnCreateAndUpdate() throws Exception {
    call(HttpMethod.POST, "/tasks", ana, "{\"title\":\"Orphan\"}").andExpect(status().isBadRequest());
    call(HttpMethod.POST, "/tasks", ana, "{\"title\":\"Orphan\",\"project\":{}}").andExpect(status().isBadRequest());
    call(HttpMethod.PUT, "/tasks/" + anaTask, ana, "{\"title\":\"Orphan\"}").andExpect(status().isBadRequest());

    call(HttpMethod.GET, "/tasks/" + anaTask, ana, null).andExpect(jsonPath("$.projectId").value(anaProject));
  }

  @Test
  void shouldKeepOwnerAfterUpdatingTask() throws Exception {
    call(HttpMethod.PUT, "/tasks/" + anaTask, ana, task("Edited", anaProject)).andExpect(status().isOk());

    call(HttpMethod.GET, "/projects", ana, null).andExpect(jsonPath("$[0].id").value(anaProject));
    call(HttpMethod.GET, "/tasks/" + anaTask, ana, null).andExpect(jsonPath("$.title").value("Edited"));
  }

  @Test
  void shouldReturn400ForNonNumericId() throws Exception {
    call(HttpMethod.GET, "/tasks/abc", ana, null).andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn404WhenDeletingTwice() throws Exception {
    call(HttpMethod.DELETE, "/tasks/" + anaTask, ana, null).andExpect(status().isNoContent());
    call(HttpMethod.DELETE, "/tasks/" + anaTask, ana, null).andExpect(status().isNotFound());
  }

  private ResultActions call(HttpMethod method, String path, String token, String body) throws Exception {
    var request = request(method, path);
    if (token != null) {
      request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    if (body != null) {
      request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
    return mockMvc.perform(request);
  }

  private String newUserToken() throws Exception {
    String body = credentials(randomName(), "Password1");
    call(HttpMethod.POST, "/auth/register", null, body).andExpect(status().isOk());
    String response = call(HttpMethod.POST, "/auth/login", null, body).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    return JsonPath.read(response, "$.token");
  }

  private Integer createProject(String token) throws Exception {
    return id(call(HttpMethod.POST, "/projects", token, "{\"name\":\"Project\"}").andExpect(status().isOk()));
  }

  private Integer id(ResultActions result) throws Exception {
    return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
  }

  private String randomName() {
    return "user" + UUID.randomUUID().toString().substring(0, 12);
  }

  private String credentials(String username, String password) {
    return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
  }

  private String task(String title, Integer projectId) {
    return "{\"title\":\"" + title + "\",\"project\":{\"id\":" + projectId + "}}";
  }
}
