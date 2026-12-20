import AVFoundation
import Foundation

/// Plays bundled linear PCM .wav notification previews and the Focus Timer completion bell via AVAudioPlayer.
public final class SoundPlayer: NSObject, AVAudioPlayerDelegate {
    public static let shared = SoundPlayer()
    private var player: AVAudioPlayer?

    private override init() {
        super.init()
    }

    public func playPreview(_ sound: ReminderSound) {
        guard !sound.isSilent, let fileName = sound.bundleFileName else {
            stop()
            return
        }
        playBundledWav(named: fileName)
    }

    public func playFocusBell() {
        playBundledWav(named: ReminderSound.focusCompletionBellFileName)
    }

    public func playBundledWav(named fileName: String) {
        stop()
        let base = (fileName as NSString).deletingPathExtension
        let ext = (fileName as NSString).pathExtension.isEmpty ? "wav" : (fileName as NSString).pathExtension
        guard let url = Bundle.main.url(forResource: base, withExtension: ext) else { return }
        do {
            try AVAudioSession.sharedInstance().setCategory(.ambient, mode: .default)
            try AVAudioSession.sharedInstance().setActive(true)
            let p = try AVAudioPlayer(contentsOf: url)
            p.delegate = self
            p.prepareToPlay()
            p.play()
            self.player = p
        } catch {
            // Audio hardware unavailable (e.g., headless CI Simulator) — degrade silently.
        }
    }

    public func stop() {
        player?.stop()
        player = nil
    }

    public func audioPlayerDidFinishPlaying(_ player: AVAudioPlayer, successfully flag: Bool) {
        if self.player === player {
            self.player = nil
        }
    }
}
