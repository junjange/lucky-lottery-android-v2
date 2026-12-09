import SwiftUI
import UIKit
import LuckyLotteryShared

/// SwiftUI 셸: TabView/NavigationStack(Liquid Glass) + .tint(브랜드그린).
/// 탭 콘텐츠는 commonMain Compose 화면을 ComposeUIViewController로 embed한다.
struct ContentView: View {
    private enum Tab: Hashable {
        case home, myNumber, randomNumber, setting
    }

    /// 탭 밖 전체화면 목적지. Android `LotteryNavHost`가 탭(`MAIN`) 밖에 둔 라우트와 같은 것들이다.
    private enum Route: Hashable {
        case randomGeneration(lottoType: String)
    }

    @SwiftUI.State private var showSplash = true
    @SwiftUI.State private var selectedTab: Tab = .home
    @SwiftUI.State private var myNumberPage: Int32 = 0
    @SwiftUI.State private var myNumberEpoch = 0
    /// 내 번호 화면이 탭 바를 요구하지 않는 상태. 지울 번호를 고르는 중이거나,
    /// 번호를 담는 전체 화면이 떠 있을 때. 이때는 탭 바를 내려 하단을 그 화면에 넘긴다.
    @SwiftUI.State private var myNumberChromeHidden = false
    @SwiftUI.State private var path: [Route] = []
    /// 떠 있는 번호 담기 화면. 내 번호 화면(Kotlin)이 요청하면 시스템 전체 화면으로 띄운다.
    @SwiftUI.State private var entry: EntryRequest?

    init() {
        // 고르지 않은 탭도 검게 둔다. 기본 회색은 네잎클로버처럼 선이 얇은 아이콘에서
        // 흐릿하게 뭉쳐 보인다. `.label`이라 라이트에서 검정, 다크에서 흰색이 된다.
        //
        // `standardAppearance`를 새로 만들어 넣지 않는다. 그러면 배경까지 함께 지정되어
        // iOS 26 탭 바의 Liquid Glass가 벗겨진다. 이 속성은 아이템 색만 건드린다.
        UITabBar.appearance().unselectedItemTintColor = .label
    }

    var body: some View {
        ZStack {
            // 스택을 TabView 밖에 둔다. 탭 안에 두고 `.toolbar(.hidden, for: .tabBar)`로 탭 바만
            // 가리면, 탭 바를 숨기고 되살리는 애니메이션이 push/pop과 맞물리지 않아
            // 돌아올 때 탭 바가 뒤늦게 따로 올라온다. 스택이 탭 바를 함께 밀어내면 감출 것이 없다.
            NavigationStack(path: $path) {
                tabShell
                    .toolbar(.hidden, for: .navigationBar)
                    .navigationDestination(for: Route.self) { route in
                        destination(for: route)
                    }
            }

            if showSplash {
                ComposeScreen {
                    IosShellKt.splashViewController {
                        withAnimation(.easeOut(duration: 0.3)) {
                            showSplash = false
                        }
                    }
                }
                .ignoresSafeArea(.all)
                .transition(.opacity)
            }
        }
        .tint(Color.brandPrimary)
        // 아래에서 올라와 X로 닫는 화면. 시스템 내비게이션 바(제목, X, 생성)를 쓴다.
        .fullScreenCover(item: $entry) { request in
            NumberEntryCover(request: request, onDone: { entry = nil })
        }
    }

    private var tabShell: some View {
        TabView(selection: $selectedTab) {
            ComposeScreen { IosShellKt.homeViewController() }
                .ignoresSafeArea(.all)
                .tabItem { Label("홈", image: "ic_home") }
                .tag(Tab.home)

            ComposeScreen {
                IosShellKt.myNumberViewController(
                    initialPage: myNumberPage,
                    onChromeHidden: { hidden in
                        withAnimation(.easeInOut(duration: 0.25)) {
                            myNumberChromeHidden = hidden.boolValue
                        }
                    },
                    openEntry: { lottoType, onSubmit in
                        // Kotlin 쪽 콜백은 KotlinUnit을 돌려주므로 Void 클로저로 감싼다.
                        entry = EntryRequest(lottoType: lottoType, onSubmit: { rows in _ = onSubmit(rows) })
                    }
                )
            }
            .id(myNumberEpoch)
            .ignoresSafeArea(.all)
            .toolbar(myNumberChromeHidden ? .hidden : .visible, for: .tabBar)
            // 다른 탭과 같이 채워진 아이콘 하나만 쓴다. 안 고른 탭에 윤곽선 아이콘을 쓰면
            // 색까지 흐려져 무엇인지 알아보기 어렵다. 고른 탭은 브랜드 색이 알려 준다.
            .tabItem { Label("내 번호", image: "ic_clover") }
            .tag(Tab.myNumber)

            ComposeScreen {
                IosShellKt.randomNumberViewController(
                    navigateToGeneration: { lottoType in
                        path.append(.randomGeneration(lottoType: lottoType))
                    }
                )
            }
            .ignoresSafeArea(.all)
            .tabItem { Label("랜덤 번호", image: "ic_plus") }
            .tag(Tab.randomNumber)

            ComposeScreen { IosShellKt.settingViewController() }
            .ignoresSafeArea(.all)
            .tabItem { Label("설정", image: "ic_settings") }
            .tag(Tab.setting)
        }
    }

    /// 탭 밖 화면들. 오른쪽에서 밀려 들어오고, 시스템 뒤로 버튼과 왼쪽 엣지 스와이프로 돌아온다.
    /// 상단 바는 시스템 내비게이션 바다. 제목과 오른쪽 버튼은 Compose 화면이 TopBarModel로 알려 준다.
    @ViewBuilder
    private func destination(for route: Route) -> some View {
        switch route {
        case .randomGeneration(let lottoType):
            RandomGenerationScreen(
                lottoType: lottoType,
                navigateToMyNumber: { page in
                    // 저장 후에는 스택을 비우고 내 번호 탭으로 보낸다.
                    path.removeAll()
                    myNumberPage = Int32(page) ?? 0
                    myNumberEpoch += 1
                    selectedTab = .myNumber
                },
                onBack: { popRoute() }
            )
        }
    }

    /// 엣지 스와이프로 이미 빠져나온 뒤에 콜백이 한 번 더 오면 빈 스택에서 지우게 되므로 확인한다.
    private func popRoute() {
        guard !path.isEmpty else { return }
        path.removeLast()
    }
}

/// 번호 담기 화면을 띄워 달라는 요청. 담은 번호는 onSubmit으로 내 번호 화면(Kotlin)에 돌아간다.
struct EntryRequest: Identifiable {
    let id = UUID()
    let lottoType: String
    let onSubmit: ([[String]]) -> Void
}

/// 랜덤 번호 생성. 뒤로 가기는 시스템 버튼이 맡고, 오른쪽 '저장'은 Compose 화면의 상태를 따른다.
struct RandomGenerationScreen: View {
    let lottoType: String
    let navigateToMyNumber: (String) -> Void
    let onBack: () -> Void
    @SwiftUI.StateObject private var bar = TopBarModel()

    var body: some View {
        ComposeScreen {
            IosShellKt.randomNumberGenerationViewController(
                lottoType: lottoType,
                topBar: bar,
                navigateToMyNumber: navigateToMyNumber,
                onBack: onBack
            )
        }
        // 내용이 반투명한 바 밑까지 그려지고, Compose가 바 높이만큼 위를 비운다.
        .ignoresSafeArea(.all)
        .navigationTitle(bar.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if let label = bar.actionLabel {
                ToolbarItem(placement: .confirmationAction) {
                    Button(label) { bar.actionTapped() }
                        .disabled(!bar.actionEnabled)
                }
            }
        }
    }
}

/// 번호 담기. 아래에서 올라오는 전체 화면이고 왼쪽 X로 닫는다(담은 게 있으면 Compose가 먼저 되묻는다).
struct NumberEntryCover: View {
    let request: EntryRequest
    let onDone: () -> Void
    @SwiftUI.StateObject private var bar = TopBarModel()

    var body: some View {
        NavigationStack {
            ComposeScreen {
                IosShellKt.numberEntryViewController(
                    lottoType: request.lottoType,
                    topBar: bar,
                    onClose: onDone,
                    onSubmit: { rows in
                        request.onSubmit(rows)
                        onDone()
                    }
                )
            }
            .ignoresSafeArea(.all)
            .navigationTitle(bar.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button { bar.navTapped() } label: { Image(systemName: "xmark") }
                        .accessibilityLabel("닫기")
                }
                if let label = bar.actionLabel {
                    ToolbarItem(placement: .confirmationAction) {
                        Button(label) { bar.actionTapped() }
                            .disabled(!bar.actionEnabled)
                    }
                }
            }
        }
        .tint(Color.brandPrimary)
    }
}

/// Compose 화면(core/ui TopBarScaffold)이 시스템 내비게이션 바에 알리는 제목과 버튼.
/// Kotlin의 SystemTopBar를 구현한다. Compose가 다시 그릴 때마다 불리므로 바뀐 값만 내보낸다.
final class TopBarModel: NSObject, ObservableObject, SystemTopBar {
    @Published private(set) var title = ""
    @Published private(set) var actionLabel: String?
    @Published private(set) var actionEnabled = false
    private var onNav: () -> Void = {}
    private var onAction: () -> Void = {}

    func show(title: String, nav: TopBarNav, onNav: @escaping () -> Void, action: TopBarAction?) {
        self.onNav = onNav
        self.onAction = action?.onClick ?? {}
        if self.title != title { self.title = title }
        if actionLabel != action?.label { actionLabel = action?.label }
        let enabled = action?.enabled ?? false
        if actionEnabled != enabled { actionEnabled = enabled }
    }

    func navTapped() { onNav() }
    func actionTapped() { onAction() }
}

/// Compose 화면 embed용 래퍼.
struct ComposeScreen: UIViewControllerRepresentable {
    let factory: () -> UIViewController

    init(factory: @escaping () -> UIViewController) {
        self.factory = factory
    }

    func makeUIViewController(context: Context) -> UIViewController {
        factory()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

#Preview {
    ContentView()
}
