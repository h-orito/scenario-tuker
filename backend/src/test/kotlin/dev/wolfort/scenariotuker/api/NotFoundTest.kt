package dev.wolfort.scenariotuker.api

import dev.wolfort.scenariotuker.application.coordinator.GameSystemCoordinator
import dev.wolfort.scenariotuker.application.coordinator.RuleBookCoordinator
import dev.wolfort.scenariotuker.application.coordinator.ScenarioCoordinator
import dev.wolfort.scenariotuker.application.service.AuthorService
import dev.wolfort.scenariotuker.application.service.GameSystemService
import dev.wolfort.scenariotuker.application.service.ParticipateService
import dev.wolfort.scenariotuker.application.service.RuleBookService
import dev.wolfort.scenariotuker.application.service.ScenarioService
import dev.wolfort.scenariotuker.application.service.UserService
import dev.wolfort.scenariotuker.fw.security.FirebaseTokenVerifier
import dev.wolfort.scenariotuker.fw.security.LoginFilter
import dev.wolfort.scenariotuker.fw.security.ScenarioTukerUserDetailService
import dev.wolfort.scenariotuker.fw.security.SecurityConfig
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * 削除済み・存在しない ID を指定したときに 404 を返すことを確認する
 * (サービスのモックは何も設定しないので findById は null を返す)
 */
@WebMvcTest(properties = ["security.corsClientUrls=http://localhost:3000"])
class NotFoundTest {

    @SpringBootConfiguration
    @EnableConfigurationProperties
    @Import(
        SecurityConfig::class,
        LoginFilter::class,
        ScenarioController::class,
        RuleBookController::class,
        GameSystemController::class
    )
    class TestConfig

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var userDetailService: ScenarioTukerUserDetailService
    @MockitoBean
    private lateinit var firebaseTokenVerifier: FirebaseTokenVerifier

    @MockitoBean
    private lateinit var scenarioCoordinator: ScenarioCoordinator
    @MockitoBean
    private lateinit var ruleBookCoordinator: RuleBookCoordinator
    @MockitoBean
    private lateinit var gameSystemCoordinator: GameSystemCoordinator
    @MockitoBean
    private lateinit var scenarioService: ScenarioService
    @MockitoBean
    private lateinit var ruleBookService: RuleBookService
    @MockitoBean
    private lateinit var gameSystemService: GameSystemService
    @MockitoBean
    private lateinit var participateService: ParticipateService
    @MockitoBean
    private lateinit var userService: UserService
    @MockitoBean
    private lateinit var authorService: AuthorService

    @Test
    fun `存在しないシナリオの通過記録は 404`() {
        mockMvc.perform(get("/scenarios/999/participates")).andExpect(status().isNotFound)
        verify(participateService, never()).findAllByScenarioId(any(), any())
    }

    @Test
    fun `存在しないルールブックの通過記録は 404`() {
        mockMvc.perform(get("/rule-books/999/participates")).andExpect(status().isNotFound)
        verify(participateService, never()).findAllByRuleBookId(any(), any())
    }

    @Test
    fun `存在しないゲームシステムのシナリオ一覧は 404`() {
        mockMvc.perform(get("/game-systems/999/scenarios")).andExpect(status().isNotFound)
        verify(scenarioService, never()).findAllByGameSystemId(any())
    }
}
