import SwiftUI
import AVKit
import QualuneIos

private let streamURL = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8"

struct ContentView: View {
    @StateObject private var viewModel = PlayerViewModel()

    var body: some View {
        VStack(spacing: 0) {
            if let player = viewModel.avPlayer {
                VideoPlayer(player: player)
                    .frame(maxWidth: .infinity)
                    .aspectRatio(16 / 9, contentMode: .fit)
            } else {
                ProgressView("Loading Qualune…")
                    .frame(maxWidth: .infinity, minHeight: 220)
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("Qualune iOS Sample")
                    .font(.headline)
                Text(viewModel.statusText)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding()
            .background(Color(.secondarySystemBackground))
        }
        .onAppear {
            viewModel.start()
        }
        .onDisappear {
            viewModel.stop()
        }
    }
}

@MainActor
final class PlayerViewModel: ObservableObject {
    @Published var avPlayer: AVPlayer?
    @Published var statusText = "Starting…"

    private var qualunePlayer: QualuneIosPlayer?
    private var tickTimer: Timer?

    func start() {
        let player = QualuneIos.shared.create()
        qualunePlayer = player
        avPlayer = player.getNativePlayer()

        player.play(url: streamURL) { error in
            Task { @MainActor in
                if let error {
                    self.statusText = "Playback error: \(error.localizedDescription)"
                } else {
                    self.statusText = "Playing Apple HLS test stream"
                }
            }
        }

        let timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { _ in
            player.tick()
        }
        RunLoop.main.add(timer, forMode: .common)
        tickTimer = timer
    }

    func stop() {
        tickTimer?.invalidate()
        tickTimer = nil
        qualunePlayer?.pause()
        qualunePlayer?.release()
        qualunePlayer = nil
        avPlayer = nil
    }
}

#Preview {
    ContentView()
}
