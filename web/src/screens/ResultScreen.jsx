import { useState } from "react";
import { Home, PawPrint, Play, Gift } from "lucide-react";
import { rewardItemById } from "../data.js";
import VillageBackground from "../components/VillageBackground.jsx";
import PetArt from "../components/PetArt.jsx";
import { StatusRow } from "../components/SharedUI.jsx";
import { ScreenFrame } from "./HomeScreen.jsx";

export default function ResultScreen({ result, petState, onContinue, onHome, onCare, onNavigateTab }) {
  const [showReward, setShowReward] = useState(Boolean(result));

  if (!result) {
    return (
      <ScreenFrame activeTab="home" onNavigateTab={onNavigateTab}>
        <VillageBackground>
          <div className="center-screen">
            <button className="primary-button" onClick={onHome}>
              <Home size={18} />
              <span>Về nhà</span>
            </button>
          </div>
        </VillageBackground>
      </ScreenFrame>
    );
  }

  return (
    <ScreenFrame activeTab="home" onNavigateTab={onNavigateTab}>
      <VillageBackground>
        <div className="screen result-screen">
          <h1 className="result-title">{result.reward.message}</h1>
          <section className="result-panel">
            <h2>{result.correctCount}/{result.totalCount} câu đúng</h2>
            <PetArt petState={petState} mood="HAPPY" bounce />
            <StatusRow
              happiness={petState.happiness}
              hunger={petState.hunger}
              health={petState.health}
            />
            <RewardList reward={result.reward} />
          </section>
          <button className="primary-button" onClick={onContinue}>
            <Play size={18} fill="currentColor" />
            <span>Tiếp tục học</span>
          </button>
          <button className="outline-button" onClick={onCare}>
            <PawPrint size={18} />
            <span>Chăm thú</span>
          </button>
          <button className="outline-button" onClick={onHome}>
            <Home size={18} />
            <span>Về nhà</span>
          </button>
        </div>
        {showReward && (
          <RewardDialog result={result} onDismiss={() => setShowReward(false)} />
        )}
      </VillageBackground>
    </ScreenFrame>
  );
}

function RewardList({ reward }) {
  return (
    <div className="reward-list">
      <RewardPill icon="⭐" value={`+${reward.stars}`} />
      <RewardPill icon="🪙" value={`+${reward.coins}`} />
      {Object.entries(reward.items).map(([itemId, count]) => (
        <RewardPill key={itemId} icon={rewardItemById[itemId].icon} value={`+${count}`} />
      ))}
    </div>
  );
}

function RewardPill({ icon, value }) {
  return (
    <span className="reward-pill">
      <span>{icon}</span>
      <strong>{value}</strong>
    </span>
  );
}

function RewardDialog({ result, onDismiss }) {
  return (
    <div className="modal-backdrop" role="presentation">
      <div className="reward-dialog" role="dialog" aria-modal="true">
        <h2>{result.reward.message}</h2>
        <p>{result.correctCount}/{result.totalCount} câu đúng</p>
        <RewardList reward={result.reward} />
        <button className="primary-button" onClick={onDismiss}>
          <Gift size={18} />
          <span>Nhận quà</span>
        </button>
      </div>
    </div>
  );
}
