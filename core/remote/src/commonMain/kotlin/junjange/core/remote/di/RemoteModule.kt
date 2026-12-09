package junjange.core.remote.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import junjange.core.remote.api.LotteryService
import junjange.core.remote.api.createLotteryService
import junjange.core.remote.engine.platformEngine
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * 앱이 시작할 때 Koin에 넣는 원격 설정. 공용 코드는 빌드 종류를 모르므로 앱(Android BuildConfig,
 * iOS 디버그 바이너리 여부)이 알려 준다. 없으면 로그를 끈 쪽으로 본다.
 */
class RemoteConfig(
    val logHttp: Boolean,
)

private const val CONNECT_TIMEOUT_MILLIS = 10_000L
private const val REQUEST_TIMEOUT_MILLIS = 15_000L

val remoteModule =
    module {
        // JSON configuration
        single {
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
                prettyPrint = true
            }
        }

        // Lottery HttpClient
        single<HttpClient>(
            qualifier =
                org.koin.core.qualifier
                    .named("lotteryHttpClient"),
        ) {
            val json: Json = get()

            HttpClient(platformEngine()) {
                install(ContentNegotiation) {
                    json(json)
                }

                // 기본값은 Darwin 60초, OkHttp는 요청 전체 제한이 없다. 홈이 1분 가까이 스켈레톤으로
                // 멈춰 있지 않게 짧게 끊고, 실패하면 '다시 시도'를 보인다.
                install(HttpTimeout) {
                    connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
                    requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
                    socketTimeoutMillis = REQUEST_TIMEOUT_MILLIS
                }

                // 요청 로그는 디버그 빌드에서만 남긴다(템플릿 docs/SECURITY.md 1장).
                if (getOrNull<RemoteConfig>()?.logHttp == true) {
                    install(Logging) {
                        level = LogLevel.INFO
                    }
                }

                defaultRequest {
                    url("https://dhlottery.co.kr")
                }
            }
        }

        // LotteryService
        single<LotteryService> {
            val lotteryHttpClient: HttpClient =
                get(
                    qualifier =
                        org.koin.core.qualifier
                            .named("lotteryHttpClient"),
                )
            Ktorfit
                .Builder()
                .httpClient(lotteryHttpClient)
                .build()
                .createLotteryService()
        }
    }
