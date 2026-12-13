package junjange.feature.home

/**
 * 복권 용지 QR에서 읽은 문자열 가운데 열어도 되는 주소만 돌려준다.
 *
 * 로또 6/45와 연금복권 720+ 용지의 QR은 동행복권(dhlottery.co.kr) 당첨 확인 페이지를 가리킨다.
 * 아무 QR이나 그대로 열면 피싱 주소를 앱이 대신 열어 주는 셈이고, Android에서는 주소가 아닌 글자를
 * 열려다 `ActivityNotFoundException`으로 앱이 죽었다. 그래서 http(s)이면서 동행복권 도메인인 것만 통과시킨다.
 */
fun lotteryQrUrlOrNull(scanned: String?): String? {
    val text = scanned?.trim().orEmpty()
    val match = URL_PATTERN.matchEntire(text) ?: return null
    val host = match.groupValues[2].lowercase()
    val isLotteryHost = host == LOTTERY_DOMAIN || host.endsWith(".$LOTTERY_DOMAIN")
    return if (isLotteryHost) text else null
}

private const val LOTTERY_DOMAIN = "dhlottery.co.kr"

// scheme://host[:port][/...]. 사용자 정보(user@host)는 받지 않는다. 'https://dhlottery.co.kr@evil.com' 같은 속임수를 막는다.
private val URL_PATTERN = Regex("""^(https?)://([A-Za-z0-9.-]+)(:\d+)?([/?#].*)?$""", RegexOption.IGNORE_CASE)
