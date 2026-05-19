import { useState, useEffect } from "react";
import { LockKeyhole, LogOut, PawPrint, Play } from "lucide-react";
import { Difficulty, careActions, petById, rewardItems, subjectById } from "../data.js";
import { careForPet } from "../petLogic.js";
import { playCare, playWrong } from "../audio.js";
import VillageBackground from "../components/VillageBackground.jsx";
import PetArt from "../components/PetArt.jsx";
import { TopBar, NeedPill, ProgressBar } from "../components/SharedUI.jsx";
import { ScreenFrame } from "./HomeScreen.jsx";

/* ─── Login ─── */
export function LoginScreen({ loading, message, onLogin }) {
  const [password, setPassword] = useState("");
  function submit(e) { e.preventDefault(); onLogin(password); }
  return (
    <main className="app-shell">
      <VillageBackground>
        <form className="login-panel" onSubmit={submit}>
          <div className="brand-block">
            <div className="brand-kicker">PET AI</div>
            <h1>Bản Làng</h1>
          </div>
          <div className="pet-row" aria-hidden="true">
            <span>🐶</span><span>🐱</span><span>🐐</span>
          </div>
          <label className="field-label" htmlFor="password">Mật khẩu test</label>
          <input id="password" type="password" value={password}
            onChange={(e) => setPassword(e.target.value)} disabled={loading}
            autoComplete="current-password" placeholder="Nhập mật khẩu" />
          {message && <p className="error-text">{message}</p>}
          <button className="primary-button" disabled={loading} type="submit">
            <LockKeyhole size={18} />
            <span>{loading ? "Đang kiểm tra..." : "Vào học"}</span>
          </button>
        </form>
      </VillageBackground>
    </main>
  );
}

/* ─── Difficulty ─── */
export function DifficultyScreen({ config, onBack, onChoose }) {
  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen difficulty-screen">
        <TopBar title="Chọn mức" onBack={onBack} />
        <h2 className="screen-subtitle">{config.gameName}</h2>
        <DifficultyCard icon="🌱" title="Mới học" subtitle="Dễ chơi" colors={config.gradient}
          onClick={() => onChoose(Difficulty.EASY)} />
        <DifficultyCard icon="🌿" title="Cố lên" subtitle="Thử thêm" colors={["#34D399", "#0F766E"]}
          onClick={() => onChoose(Difficulty.MEDIUM)} />
        <DifficultyCard icon="🌳" title="Giỏi hơn" subtitle="Thử thách" colors={["#EF4444", "#991B1B"]}
          onClick={() => onChoose(Difficulty.HARD)} />
      </div>
    </VillageBackground>
  );
}

function DifficultyCard({ icon, title, subtitle, colors, locked = false, onClick = () => {} }) {
  return (
    <button className={`difficulty-card ${locked ? "locked" : ""}`}
      style={{ "--from": colors[0], "--to": colors[1] }} disabled={locked} onClick={onClick}>
      <span className="difficulty-icon">{icon}</span>
      <span className="difficulty-copy">
        <strong>{title}</strong><small>{subtitle}</small>
      </span>
      {locked ? <LockKeyhole size={27} /> : <Play size={30} fill="currentColor" />}
    </button>
  );
}

/* ─── Pet Care ─── */
export function PetCareScreen({ petState, onCare, onInventory, onNavigateTab }) {
  const [message, setMessage] = useState(`${petState.name} đang chờ em!`);
  const [mood, setMood] = useState("IDLE");
  useEffect(() => { setMessage(`${petState.name} đang chờ em!`); }, [petState.species]);

  function handleAction(actionId) {
    const attempt = onCare(actionId);
    setMessage(attempt.message);
    setMood(attempt.success ? moodForAction(actionId) : "HUNGRY");
    if (attempt.success) playCare(attempt.message); else playWrong(attempt.message);
  }

  return (
    <ScreenFrame activeTab="pet-care" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#F97316">
        <div className="screen pet-care-screen">
          <h1 className="room-title">🐾 Nhà của {petState.name}</h1>
          <section className="pet-room">
            <div className="room-window" /><div className="room-sun" /><div className="room-floor" />
            <div className="speech-bubble">{message}</div>
            <div className="need-row">
              <NeedPill icon="❤️" value={petState.happiness} color="#EF4444" />
              <NeedPill icon="🍚" value={petState.hunger} color="#F97316" />
              <NeedPill icon="🧼" value={petState.cleanliness} color="#06B6D4" />
            </div>
            <PetArt petState={petState} mood={mood} bounce={mood === "DANCING" || mood === "HAPPY"} />
            <div className="life-toys" aria-hidden="true">
              <span>🍚<small>Bát ăn</small></span>
              <span>🎾<small>Bóng</small></span>
              <span>🎵<small>Nhạc</small></span>
            </div>
            <div className="growth-label">🐾 Lớn {petState.bodySize}/100</div>
          </section>
          <section className="care-grid">
            {careActions.map((a) => (
              <CareButton key={a.id} action={a} onClick={() => handleAction(a.id)} />
            ))}
            <CareButton action={{ id: "INVENTORY", label: "Tủ đồ", icon: "👕" }} onClick={onInventory} />
          </section>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function CareButton({ action, onClick }) {
  return (
    <button className="care-button" onClick={onClick}>
      <span>{action.icon}</span><strong>{action.label}</strong>
    </button>
  );
}

/* ─── Inventory ─── */
export function InventoryScreen({ petState, onBackToPet, onNavigateTab }) {
  return (
    <ScreenFrame activeTab="inventory" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#8B5CF6">
        <div className="screen inventory-screen">
          <h1 className="page-title">🎁 Tủ đồ</h1>
          <section className="inventory-grid">
            {rewardItems.map((item) => (
              <div className={`inventory-card ${(petState.inventory[item.id] || 0) > 0 ? "" : "empty"}`} key={item.id}>
                <span>{item.icon}</span><strong>{item.title}</strong>
                <em>x{petState.inventory[item.id] || 0}</em>
              </div>
            ))}
          </section>
          <button className="primary-button" onClick={onBackToPet}>
            <PawPrint size={18} /><span>Chăm thú</span>
          </button>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

/* ─── Profile ─── */
export function ProfileScreen({ petState, onLogout, onNavigateTab }) {
  const bestSubject = subjectById[petState.bestSubject] || subjectById.MATH;
  return (
    <ScreenFrame activeTab="profile" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#0EA5E9">
        <div className="screen profile-screen">
          <h1 className="page-title">👤 Hồ sơ</h1>
          <section className="profile-panel">
            <h2>Học sinh bán trú</h2>
            <PetArt petState={petState} mood="IDLE" bounce />
            <p>{petState.name} <span>•</span> Cấp {petState.level}</p>
          </section>
          <section className="profile-stats">
            <ProfileStat icon="⭐" label="Tổng sao" value={petState.stars} />
            <ProfileStat icon="📘" label="Đã học" value={`${petState.totalQuestions} câu`} />
            <ProfileStat icon="🏆" label="Môn tốt" value={bestSubject.shortName} />
            <ProfileStat icon="🔥" label="Chuỗi ngày" value={`${petState.streakDays} ngày`} />
            <ProfileStat icon="🪙" label="Xu bản làng" value={petState.coins} />
          </section>
          <button className="outline-button logout-button" onClick={onLogout}>
            <LogOut size={18} /><span>Đăng xuất</span>
          </button>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function ProfileStat({ icon, label, value }) {
  return (
    <div className="profile-stat">
      <span>{icon}</span><strong>{label}</strong><em>{value}</em>
    </div>
  );
}

function moodForAction(actionId) {
  switch (actionId) {
    case "FEED": return "EATING";
    case "WASH": return "BATHING";
    case "SLEEP": return "SLEEPY";
    case "SING": return "SINGING";
    case "PLAY": case "DANCE": return "DANCING";
    default: return "IDLE";
  }
}
