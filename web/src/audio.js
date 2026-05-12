let audioContext;

function getAudioContext() {
  if (!audioContext) {
    const AudioContext = window.AudioContext || window.webkitAudioContext;
    if (!AudioContext) return null;
    audioContext = new AudioContext();
  }
  return audioContext;
}

function beep(frequency, duration, delay = 0) {
  const context = getAudioContext();
  if (!context) return;
  const startedAt = context.currentTime + delay;
  const oscillator = context.createOscillator();
  const gain = context.createGain();
  oscillator.type = "sine";
  oscillator.frequency.value = frequency;
  gain.gain.setValueAtTime(0.0001, startedAt);
  gain.gain.exponentialRampToValueAtTime(0.12, startedAt + 0.02);
  gain.gain.exponentialRampToValueAtTime(0.0001, startedAt + duration);
  oscillator.connect(gain).connect(context.destination);
  oscillator.start(startedAt);
  oscillator.stop(startedAt + duration + 0.03);
}

function speak(message, { pitch = 1, rate = 1 } = {}) {
  if (!("speechSynthesis" in window)) return;
  const utterance = new SpeechSynthesisUtterance(message);
  utterance.lang = "vi-VN";
  utterance.pitch = pitch;
  utterance.rate = rate;
  window.speechSynthesis.cancel();
  window.speechSynthesis.speak(utterance);
}

export function playCorrect(message) {
  beep(880, 0.1);
  beep(1175, 0.14, 0.12);
  beep(1567, 0.1, 0.3);
  speak(message, { pitch: 1.18, rate: 1.03 });
}

export function playWrong(message) {
  beep(240, 0.18);
  speak(message, { pitch: 0.96, rate: 0.98 });
}

export function playCare(message) {
  beep(660, 0.08);
  beep(990, 0.12, 0.1);
  speak(message, { pitch: 1.08, rate: 1 });
}
