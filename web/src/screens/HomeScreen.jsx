import { Coins, Package, Star } from "lucide-react";
import { petCatalog, petById } from "../data.js";
import { createInitialPetState, inventoryTotal, isAnimalFullyCompleted, completedSubjectsFor } from "../petLogic.js";
import { subjects } from "../data.js";
import VillageBackground from "../components/VillageBackground.jsx";
import PetArt from "../components/PetArt.jsx";
import { TopCounter, StatusRow } from "../components/SharedUI.jsx";

export default function HomeScreen({ petState, onSelectAnimal, onNavigateTab }) {
  return (
    <ScreenFrame activeTab="home" onNavigateTab={onNavigateTab}>
      <VillageBackground>
        <div className="screen-scroll home-layout">
          <header className="home-header">
            <div>
              <p>PET AI</p>
              <h1>Bản Làng</h1>
            </div>
            <div className="top-counters">
              <TopCounter icon={<Coins size={18} />} value={petState.coins} />
              <TopCounter icon={<Star size={18} />} value={petState.stars} />
              <TopCounter icon={<Package size={18} />} value={inventoryTotal(petState)} />
            </div>
          </header>

          <section className="pet-stage" aria-label={`Thú cưng ${petState.name}`}>
            <PetArt petState={petState} mood="IDLE" bounce />
          </section>

          <StatusRow
            happiness={petState.happiness}
            hunger={petState.hunger}
            health={petState.health}
          />

          <h2 className="pet-title">
            {petById[petState.species].emoji} {petState.name}
            <span> Cấp {petState.level}</span>
          </h2>

          <div className="section-label">🐾 Chọn bạn thú cưng để cùng học</div>

          <section className="animal-grid">
            {petCatalog.map((pet) => {
              const completed = completedSubjectsFor(petState, pet.id);
              const totalSubjects = subjects.length;
              const fullyDone = isAnimalFullyCompleted(petState, pet.id);
              return (
                <button
                  key={pet.id}
                  className={`animal-card ${fullyDone ? "completed" : ""}`}
                  style={{ "--from": pet.gradient[0], "--to": pet.gradient[1] }}
                  onClick={() => onSelectAnimal(pet.id)}
                >
                  {fullyDone && <span className="animal-badge">🎉</span>}
                  <PetArt
                    petState={{ ...createInitialPetState(), species: pet.id, name: pet.displayName }}
                    mood="HAPPY"
                    compact
                    bounce={petState.species === pet.id}
                  />
                  <strong className="animal-name">{pet.displayName}</strong>
                  <span className="animal-meta">{pet.typeName} • {pet.trait}</span>
                  <span className="animal-progress-label">
                    {completed.length}/{totalSubjects} môn
                  </span>
                  <span className="animal-progress-bar">
                    <span style={{ width: `${(completed.length / totalSubjects) * 100}%` }} />
                  </span>
                </button>
              );
            })}
          </section>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

/* Reusable bottom bar frame */
import { Home, PawPrint, Gift, UserRound } from "lucide-react";

const tabs = [
  { id: "home", label: "Trang chủ", icon: Home },
  { id: "pet-care", label: "Thú cưng", icon: PawPrint },
  { id: "inventory", label: "Quà", icon: Gift },
  { id: "profile", label: "Hồ sơ", icon: UserRound },
];

export function ScreenFrame({ children, activeTab, onNavigateTab }) {
  return (
    <div className="screen-frame">
      <div className="screen-content">{children}</div>
      <BottomBar activeTab={activeTab} onNavigateTab={onNavigateTab} />
    </div>
  );
}

function BottomBar({ activeTab, onNavigateTab }) {
  return (
    <nav className="bottom-bar" aria-label="Điều hướng chính">
      {tabs.map((tab) => {
        const Icon = tab.icon;
        return (
          <button
            key={tab.id}
            className={activeTab === tab.id ? "active" : ""}
            onClick={() => onNavigateTab(tab.id)}
          >
            <Icon size={20} />
            <span>{tab.label}</span>
          </button>
        );
      })}
    </nav>
  );
}
