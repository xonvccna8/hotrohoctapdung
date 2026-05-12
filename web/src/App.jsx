import { useEffect, useMemo, useRef, useState } from "react";
import {
  ArrowLeft,
  Coins,
  Dumbbell,
  Gift,
  Heart,
  Home,
  LockKeyhole,
  LogOut,
  Package,
  PawPrint,
  Play,
  Star,
  UserRound,
  Utensils,
  Volume2,
} from "lucide-react";
import {
  Difficulty,
  careActions,
  petById,
  petCatalog,
  questionsFor,
  rewardFor,
  rewardItemById,
  rewardItems,
  subjectById,
  subjects,
} from "./data.js";
import { clearSession, loginWithPassword, savedSessionIsValid } from "./auth.js";
import {
  applyAnswer,
  applyReward,
  careForPet,
  chooseSpecies,
  createInitialPetState,
  growthScale,
  inventoryTotal,
  normalizePetState,
} from "./petLogic.js";
import { playCare, playCorrect, playWrong } from "./audio.js";

const PET_STATE_KEY = "pet_ai_web_pet_state";

const tabs = [
  { id: "home", label: "Trang chủ", icon: Home },
  { id: "pet-care", label: "Thú cưng", icon: PawPrint },
  { id: "inventory", label: "Quà", icon: Gift },
  { id: "profile", label: "Hồ sơ", icon: UserRound },
];

export default function App() {
  const [accessGranted, setAccessGranted] = useState(false);
  const [checkingAccess, setCheckingAccess] = useState(true);
  const [accessMessage, setAccessMessage] = useState("");
  const [route, setRoute] = useState({ name: "home" });
  const [history, setHistory] = useState([]);
  const [latestResult, setLatestResult] = useState(null);
  const [petState, setPetState] = useState(() => {
    try {
      return normalizePetState(JSON.parse(localStorage.getItem(PET_STATE_KEY)));
    } catch {
      return createInitialPetState();
    }
  });

  useEffect(() => {
    let cancelled = false;
    savedSessionIsValid().then((result) => {
      if (cancelled) return;
      setAccessGranted(result.success);
      setAccessMessage(result.success ? "" : result.message);
      setCheckingAccess(false);
    });
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (!accessGranted) return undefined;
    const intervalId = window.setInterval(async () => {
      const result = await savedSessionIsValid();
      if (!result.success) {
        setAccessGranted(false);
        setAccessMessage(result.message);
        setRoute({ name: "home" });
        setHistory([]);
      }
    }, 15_000);
    return () => window.clearInterval(intervalId);
  }, [accessGranted]);

  useEffect(() => {
    localStorage.setItem(PET_STATE_KEY, JSON.stringify(petState));
  }, [petState]);

  function navigate(nextRoute, options = {}) {
    const { replace = false, reset = false } = options;
    if (reset) {
      setHistory([]);
    } else if (!replace) {
      setHistory((items) => [...items, route]);
    }
    setRoute(nextRoute);
  }

  function goBack() {
    setHistory((items) => {
      const nextItems = [...items];
      const previous = nextItems.pop();
      setRoute(previous || { name: "home" });
      return nextItems;
    });
  }

  function navigateTab(tabId) {
    setRoute({ name: tabId });
    setHistory([]);
  }

  async function handleLogin(password) {
    setCheckingAccess(true);
    setAccessMessage("");
    const result = await loginWithPassword(password);
    setCheckingAccess(false);
    if (result.success) {
      setAccessGranted(true);
      setAccessMessage("");
      setRoute({ name: "home" });
      setHistory([]);
    } else {
      setAccessMessage(result.message);
    }
  }

  function handleLogout() {
    clearSession();
    setAccessGranted(false);
    setAccessMessage("Vui lòng đăng nhập.");
    setRoute({ name: "home" });
    setHistory([]);
  }

  if (!accessGranted) {
    return (
      <LoginScreen
        loading={checkingAccess}
        message={accessMessage}
        onLogin={handleLogin}
      />
    );
  }

  const currentSubject = subjectById[route.subject] || subjectById.MATH;

  return (
    <main className="app-shell">
      {route.name === "home" && (
        <HomeScreen
          petState={petState}
          onSubjectClick={(subjectId) => navigate({ name: "intro", subject: subjectId })}
          onNavigateTab={navigateTab}
        />
      )}
      {route.name === "intro" && (
        <SubjectIntroScreen
          config={currentSubject}
          onBack={goBack}
          onPlay={() => navigate({ name: "pet-select", subject: currentSubject.id })}
        />
      )}
      {route.name === "pet-select" && (
        <PetSelectScreen
          config={currentSubject}
          currentSpecies={petState.species}
          onBack={goBack}
          onChoose={(speciesId) => {
            setPetState((state) => chooseSpecies(state, speciesId));
            navigate({ name: "difficulty", subject: currentSubject.id });
          }}
        />
      )}
      {route.name === "difficulty" && (
        <DifficultyScreen
          config={currentSubject}
          onBack={goBack}
          onChoose={(difficulty) =>
            navigate({
              name: "game",
              subject: currentSubject.id,
              difficulty,
            })
          }
        />
      )}
      {route.name === "game" && (
        <GameScreen
          key={`${route.subject}-${route.difficulty}`}
          config={currentSubject}
          difficulty={route.difficulty || Difficulty.EASY}
          petState={petState}
          setPetState={setPetState}
          onBack={goBack}
          onFinish={(correctCount, totalCount) => {
            const reward = rewardFor(correctCount);
            const result = {
              subject: currentSubject.id,
              gameName: currentSubject.gameName,
              correctCount,
              totalCount,
              reward,
            };
            setLatestResult(result);
            setPetState((state) => applyReward(state, reward, correctCount, currentSubject.id));
            navigate({ name: "result" }, { reset: true });
          }}
        />
      )}
      {route.name === "result" && (
        <ResultScreen
          result={latestResult}
          petState={petState}
          onPlayAgain={(subjectId) => navigate({ name: "pet-select", subject: subjectId })}
          onHome={() => navigate({ name: "home" }, { reset: true })}
          onCare={() => navigate({ name: "pet-care" }, { reset: true })}
          onNavigateTab={navigateTab}
        />
      )}
      {route.name === "pet-care" && (
        <PetCareScreen
          petState={petState}
          onCare={(actionId) => {
            const attempt = careForPet(petState, actionId);
            setPetState(attempt.petState);
            return attempt;
          }}
          onInventory={() => navigate({ name: "inventory" })}
          onNavigateTab={navigateTab}
        />
      )}
      {route.name === "inventory" && (
        <InventoryScreen
          petState={petState}
          onBackToPet={() => navigate({ name: "pet-care" })}
          onNavigateTab={navigateTab}
        />
      )}
      {route.name === "profile" && (
        <ProfileScreen
          petState={petState}
          onLogout={handleLogout}
          onNavigateTab={navigateTab}
        />
      )}
    </main>
  );
}

function LoginScreen({ loading, message, onLogin }) {
  const [password, setPassword] = useState("");

  function submit(event) {
    event.preventDefault();
    onLogin(password);
  }

  return (
    <main className="app-shell">
      <VillageBackground>
        <form className="login-panel" onSubmit={submit}>
          <div className="brand-block">
            <div className="brand-kicker">PET AI</div>
            <h1>Bản Làng</h1>
          </div>
          <div className="pet-row" aria-hidden="true">
            <span>🐶</span>
            <span>🐱</span>
            <span>🐐</span>
          </div>
          <label className="field-label" htmlFor="password">
            Mật khẩu test
          </label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            disabled={loading}
            autoComplete="current-password"
            placeholder="Nhập mật khẩu"
          />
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

function HomeScreen({ petState, onSubjectClick, onNavigateTab }) {
  const normalSubjects = subjects.filter((subject) => subject.id !== "LOCAL_EDUCATION");
  const localSubject = subjectById.LOCAL_EDUCATION;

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

          <section className="subject-grid">
            {normalSubjects.map((subject) => (
              <SubjectCard
                key={subject.id}
                config={subject}
                onClick={() => onSubjectClick(subject.id)}
              />
            ))}
            <SubjectCard
              config={localSubject}
              featured
              onClick={() => onSubjectClick(localSubject.id)}
            />
          </section>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function SubjectIntroScreen({ config, onBack, onPlay }) {
  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen intro-screen">
        <TopBar onBack={onBack} />
        <section className="intro-panel">
          <div
            className="subject-orb"
            style={{ "--from": config.gradient[0], "--to": config.gradient[1] }}
          >
            {config.icon}
          </div>
          <h1 style={{ color: config.gradient[1] }}>{config.title}</h1>
          <h2>{config.gameName}</h2>
          <p>{config.description}</p>
          <div className="scene-emoji" aria-hidden="true">
            {config.sceneIcon}
          </div>
        </section>
        <button className="primary-button large" onClick={onPlay}>
          <Play size={22} fill="currentColor" />
          <span>Chơi ngay</span>
        </button>
      </div>
    </VillageBackground>
  );
}

function PetSelectScreen({ config, currentSpecies, onBack, onChoose }) {
  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen pet-select-screen">
        <TopBar
          title="Chọn thú cưng"
          subtitle={config.gameName}
          onBack={onBack}
        />
        <div className="hint-panel">Chọn một bạn để nuôi và cùng học.</div>
        <section className="pet-choice-grid">
          {petCatalog.map((pet) => (
            <button
              key={pet.id}
              className={`pet-choice ${currentSpecies === pet.id ? "selected" : ""}`}
              style={{ "--from": pet.gradient[0], "--to": pet.gradient[1] }}
              onClick={() => onChoose(pet.id)}
            >
              <span className="pet-choice-top">
                <span>{currentSpecies === pet.id ? "✅" : "🐾"}</span>
                <span>{pet.snack}</span>
              </span>
              <PetArt
                petState={{ ...createInitialPetState(), species: pet.id, name: pet.displayName }}
                mood="HAPPY"
                compact
                bounce={currentSpecies === pet.id}
              />
              <span className="pet-choice-name">{pet.displayName}</span>
              <span className="pet-choice-meta">
                {pet.typeName} • {pet.trait}
              </span>
              <span className="pet-choice-place">{pet.homePlace}</span>
            </button>
          ))}
        </section>
      </div>
    </VillageBackground>
  );
}

function DifficultyScreen({ config, onBack, onChoose }) {
  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen difficulty-screen">
        <TopBar title="Chọn mức" onBack={onBack} />
        <h2 className="screen-subtitle">{config.gameName}</h2>
        <DifficultyCard
          icon="🌱"
          title="Mới học"
          subtitle="Dễ chơi"
          colors={config.gradient}
          onClick={() => onChoose(Difficulty.EASY)}
        />
        <DifficultyCard
          icon="🌿"
          title="Cố lên"
          subtitle="Thử thêm"
          colors={["#34D399", "#0F766E"]}
          onClick={() => onChoose(Difficulty.MEDIUM)}
        />
        <DifficultyCard
          icon="🌳"
          title="Giỏi hơn"
          subtitle="Sắp mở"
          colors={["#94A3B8", "#64748B"]}
          locked
        />
      </div>
    </VillageBackground>
  );
}

function GameScreen({ config, difficulty, petState, setPetState, onBack, onFinish }) {
  const questions = useMemo(
    () => questionsFor(config.id, difficulty),
    [config.id, difficulty],
  );
  const [questionIndex, setQuestionIndex] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [answerWasCorrect, setAnswerWasCorrect] = useState(null);
  const [feedbackMessage, setFeedbackMessage] = useState("");
  const [correctCount, setCorrectCount] = useState(0);
  const timeoutRef = useRef();
  const question = questions[questionIndex];

  useEffect(
    () => () => {
      if (timeoutRef.current) window.clearTimeout(timeoutRef.current);
    },
    [],
  );

  function chooseAnswer(index) {
    if (selectedAnswer !== null) return;
    const correct = index === question.correct;
    const nextCorrectCount = correct ? correctCount + 1 : correctCount;
    const message = correct
      ? correctPraise(petState.name, nextCorrectCount)
      : encouragement(petState.name);

    if (correct) {
      setCorrectCount(nextCorrectCount);
      playCorrect(message);
    } else {
      playWrong(message);
    }

    setSelectedAnswer(index);
    setAnswerWasCorrect(correct);
    setFeedbackMessage(message);
    setPetState((state) => applyAnswer(state, correct, config.id));

    timeoutRef.current = window.setTimeout(() => {
      if (questionIndex === questions.length - 1) {
        onFinish(nextCorrectCount, questions.length);
      } else {
        setQuestionIndex((value) => value + 1);
        setSelectedAnswer(null);
        setAnswerWasCorrect(null);
        setFeedbackMessage("");
      }
    }, 1700);
  }

  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen game-screen">
        <div className="game-top-bar">
          <CircleButton label="Quay lại" onClick={onBack}>
            <ArrowLeft size={22} />
          </CircleButton>
          <div className="game-progress-card">
            <h1>{config.gameName}</h1>
            <ProgressBar value={(questionIndex + 1) / questions.length} color="#F97316" />
          </div>
          <div className="round-counter">
            <strong>
              {questionIndex + 1}/{questions.length}
            </strong>
            <span>💪 {petState.health}</span>
          </div>
        </div>

        <section className="game-arena">
          <div className="path-row" aria-hidden="true">
            {questions.map((_, index) => (
              <span
                key={index}
                className={index <= questionIndex ? "active" : ""}
              >
                {index <= questionIndex ? config.sceneIcon : "•"}
              </span>
            ))}
          </div>

          <div className="game-pet-wrap">
            <PetArt
              petState={petState}
              mood={
                answerWasCorrect === true
                  ? "DANCING"
                  : answerWasCorrect === false
                    ? "HUNGRY"
                    : "IDLE"
              }
              bounce={answerWasCorrect === true}
            />
          </div>

          <GrowthMeter bodySize={petState.bodySize} />

          {selectedAnswer !== null && (
            <div className={`feedback-burst ${answerWasCorrect ? "correct" : "wrong"}`}>
              <strong>
                {answerWasCorrect
                  ? "🎉 +10 EXP • +18 lớn • Lớn lên!"
                  : "🌱 -12 nhỏ • Cố lên nhé!"}
              </strong>
              <span>{feedbackMessage}</span>
            </div>
          )}

          <QuestionCard
            question={question}
            explanation={answerWasCorrect === false ? question.explanation : ""}
          />
        </section>

        <section className="answer-list">
          {question.options.map((option, index) => {
            const chosen = selectedAnswer !== null;
            const isCorrectOption = question.correct === index;
            const isSelected = selectedAnswer === index;
            return (
              <button
                key={option}
                className={[
                  "answer-button",
                  chosen && isCorrectOption ? "correct" : "",
                  chosen && isSelected && !isCorrectOption ? "wrong" : "",
                ]
                  .filter(Boolean)
                  .join(" ")}
                disabled={chosen}
                onClick={() => chooseAnswer(index)}
              >
                {option}
              </button>
            );
          })}
        </section>
      </div>
    </VillageBackground>
  );
}

function ResultScreen({ result, petState, onPlayAgain, onHome, onCare, onNavigateTab }) {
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
            <h2>
              {result.correctCount}/{result.totalCount} câu đúng
            </h2>
            <PetArt petState={petState} mood="HAPPY" bounce />
            <StatusRow
              happiness={petState.happiness}
              hunger={petState.hunger}
              health={petState.health}
            />
            <RewardList reward={result.reward} />
          </section>
          <button className="primary-button" onClick={() => onPlayAgain(result.subject)}>
            <Play size={18} fill="currentColor" />
            <span>Chơi tiếp</span>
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

function PetCareScreen({ petState, onCare, onInventory, onNavigateTab }) {
  const [message, setMessage] = useState(`${petState.name} đang chờ em!`);
  const [mood, setMood] = useState("IDLE");

  useEffect(() => {
    setMessage(`${petState.name} đang chờ em!`);
  }, [petState.species]);

  function handleAction(actionId) {
    const attempt = onCare(actionId);
    setMessage(attempt.message);
    setMood(attempt.success ? moodForAction(actionId) : "HUNGRY");
    if (attempt.success) {
      playCare(attempt.message);
    } else {
      playWrong(attempt.message);
    }
  }

  return (
    <ScreenFrame activeTab="pet-care" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#F97316">
        <div className="screen pet-care-screen">
          <h1 className="room-title">🐾 Nhà của {petState.name}</h1>
          <section className="pet-room">
            <div className="room-window" />
            <div className="room-sun" />
            <div className="room-floor" />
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
            {careActions.map((action) => (
              <CareButton key={action.id} action={action} onClick={() => handleAction(action.id)} />
            ))}
            <CareButton
              action={{ id: "INVENTORY", label: "Tủ đồ", icon: "👕" }}
              onClick={onInventory}
            />
          </section>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function InventoryScreen({ petState, onBackToPet, onNavigateTab }) {
  return (
    <ScreenFrame activeTab="inventory" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#8B5CF6">
        <div className="screen inventory-screen">
          <h1 className="page-title">🎁 Tủ đồ</h1>
          <section className="inventory-grid">
            {rewardItems.map((item) => (
              <div
                className={`inventory-card ${(petState.inventory[item.id] || 0) > 0 ? "" : "empty"}`}
                key={item.id}
              >
                <span>{item.icon}</span>
                <strong>{item.title}</strong>
                <em>x{petState.inventory[item.id] || 0}</em>
              </div>
            ))}
          </section>
          <button className="primary-button" onClick={onBackToPet}>
            <PawPrint size={18} />
            <span>Chăm thú</span>
          </button>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function ProfileScreen({ petState, onLogout, onNavigateTab }) {
  const bestSubject = subjectById[petState.bestSubject] || subjectById.MATH;

  return (
    <ScreenFrame activeTab="profile" onNavigateTab={onNavigateTab}>
      <VillageBackground accent="#0EA5E9">
        <div className="screen profile-screen">
          <h1 className="page-title">👤 Hồ sơ</h1>
          <section className="profile-panel">
            <h2>Học sinh bán trú</h2>
            <PetArt petState={petState} mood="IDLE" bounce />
            <p>
              {petState.name} <span>•</span> Cấp {petState.level}
            </p>
          </section>
          <section className="profile-stats">
            <ProfileStat icon="⭐" label="Tổng sao" value={petState.stars} />
            <ProfileStat icon="📘" label="Đã học" value={`${petState.totalQuestions} câu`} />
            <ProfileStat icon="🏆" label="Môn tốt" value={bestSubject.shortName} />
            <ProfileStat icon="🔥" label="Chuỗi ngày" value={`${petState.streakDays} ngày`} />
            <ProfileStat icon="🪙" label="Xu bản làng" value={petState.coins} />
          </section>
          <button className="outline-button logout-button" onClick={onLogout}>
            <LogOut size={18} />
            <span>Đăng xuất</span>
          </button>
        </div>
      </VillageBackground>
    </ScreenFrame>
  );
}

function ScreenFrame({ children, activeTab, onNavigateTab }) {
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

function VillageBackground({ children, accent = "#65A30D" }) {
  return (
    <div className="village-bg" style={{ "--accent": accent }}>
      <div className="cloud cloud-one" />
      <div className="cloud cloud-two" />
      <div className="sun" />
      <div className="mountain far" />
      <div className="mountain near" />
      <div className="fields" />
      <div className="stilt-house" />
      <div className="village-content">{children}</div>
    </div>
  );
}

function TopBar({ title, subtitle, onBack }) {
  return (
    <header className="top-bar">
      <CircleButton label="Quay lại" onClick={onBack}>
        <ArrowLeft size={22} />
      </CircleButton>
      <div className="top-bar-title">
        {title && <h1>{title}</h1>}
        {subtitle && <p>{subtitle}</p>}
      </div>
      <CircleButton label="Nghe">
        <Volume2 size={21} />
      </CircleButton>
    </header>
  );
}

function CircleButton({ label, onClick = () => {}, children }) {
  return (
    <button className="circle-button" aria-label={label} title={label} onClick={onClick}>
      {children}
    </button>
  );
}

function TopCounter({ icon, value }) {
  return (
    <div className="top-counter">
      {icon}
      <span>{value}</span>
    </div>
  );
}

function SubjectCard({ config, featured = false, onClick }) {
  return (
    <button
      className={`subject-card ${featured ? "featured" : ""}`}
      style={{ "--from": config.gradient[0], "--to": config.gradient[1] }}
      onClick={onClick}
    >
      <span className="subject-icon">{config.icon}</span>
      <strong>{config.shortName}</strong>
      {featured && <small>Nhiệm vụ đặc biệt</small>}
    </button>
  );
}

function DifficultyCard({ icon, title, subtitle, colors, locked = false, onClick = () => {} }) {
  return (
    <button
      className={`difficulty-card ${locked ? "locked" : ""}`}
      style={{ "--from": colors[0], "--to": colors[1] }}
      disabled={locked}
      onClick={onClick}
    >
      <span className="difficulty-icon">{icon}</span>
      <span className="difficulty-copy">
        <strong>{title}</strong>
        <small>{subtitle}</small>
      </span>
      {locked ? <LockKeyhole size={27} /> : <Play size={30} fill="currentColor" />}
    </button>
  );
}

function StatusRow({ happiness, hunger, health }) {
  return (
    <div className="status-row">
      <StatusChip icon={<Heart size={16} fill="currentColor" />} label="Vui" value={happiness} color="#EF4444" />
      <StatusChip icon={<Utensils size={16} />} label="No" value={hunger} color="#F97316" />
      <StatusChip icon={<Dumbbell size={16} />} label="Khỏe" value={health} color="#22C55E" />
    </div>
  );
}

function StatusChip({ icon, label, value, color }) {
  return (
    <div className="status-chip">
      <span>
        {icon}
        {label}
      </span>
      <ProgressBar value={value / 100} color={color} />
    </div>
  );
}

function ProgressBar({ value, color }) {
  return (
    <span className="progress-track" style={{ "--color": color }}>
      <span style={{ width: `${Math.max(0, Math.min(1, value)) * 100}%` }} />
    </span>
  );
}

function PetArt({ petState, mood = "IDLE", bounce = false, compact = false }) {
  const species = petById[petState.species] || petById.CUN_PO;
  const scale = growthScale(petState);
  const style = { "--pet-scale": compact ? 0.78 : scale };

  if (species.id !== "CUN_PO") {
    return (
      <div
        className={`pet-art emoji-pet mood-${mood.toLowerCase()} ${bounce ? "bounce" : ""} ${compact ? "compact" : ""}`}
        style={style}
        aria-label={species.displayName}
      >
        <div className="emoji-bubble">
          <span>{species.emoji}</span>
          <div className="pet-scarf" />
          <em>{petState.level || 1}</em>
        </div>
      </div>
    );
  }

  return (
    <div
      className={`pet-art dog-pet mood-${mood.toLowerCase()} ${bounce ? "bounce" : ""} ${compact ? "compact" : ""}`}
      style={style}
      aria-label={species.displayName}
    >
      <svg viewBox="0 0 220 220" role="img">
        <ellipse className="pet-shadow" cx="110" cy="190" rx="58" ry="12" />
        <path className="tail" d="M158 130 C198 98 202 152 168 151" />
        <ellipse className="leg left-leg" cx="72" cy="155" rx="17" ry="31" />
        <ellipse className="leg right-leg" cx="148" cy="155" rx="17" ry="31" />
        <ellipse className="body" cx="110" cy="148" rx="53" ry="43" />
        <ellipse className="ear left-ear" cx="69" cy="78" rx="20" ry="34" />
        <ellipse className="ear right-ear" cx="151" cy="78" rx="20" ry="34" />
        <circle className="head" cx="110" cy="91" r="49" />
        <ellipse className="muzzle" cx="110" cy="111" rx="29" ry="21" />
        <circle className="eye" cx="91" cy="86" r="5.5" />
        <circle className="eye" cx="129" cy="86" r="5.5" />
        <circle className="eye-shine" cx="89" cy="84" r="1.6" />
        <circle className="eye-shine" cx="127" cy="84" r="1.6" />
        <circle className="nose" cx="110" cy="105" r="5.3" />
        <path className="mouth" d="M96 116 Q110 130 124 116" />
        <path className="scarf" d="M70 130 L150 130 L139 150 L82 150 Z" />
        <path className="scarf-stripe one" d="M82 132 L90 148" />
        <path className="scarf-stripe two" d="M103 132 L111 148" />
        <path className="scarf-stripe three" d="M124 132 L132 148" />
        <circle className="level-badge" cx="139" cy="143" r="9" />
        <text className="level-text" x="139" y="147">
          {petState.level || 1}
        </text>
        {(mood === "DANCING" || mood === "SINGING") && (
          <>
            <text className="music-note pink" x="165" y="50">
              ♪
            </text>
            <text className="music-note blue" x="45" y="66">
              ♫
            </text>
          </>
        )}
        {(mood === "EATING" || mood === "HUNGRY") && (
          <text className="food-note" x="49" y="176">
            {mood === "EATING" ? "🍚" : "đói"}
          </text>
        )}
        {mood === "SLEEPY" && (
          <text className="sleep-note" x="164" y="49">
            Z
          </text>
        )}
        {mood === "BATHING" && (
          <>
            <circle className="bubble" cx="59" cy="58" r="6" />
            <circle className="bubble" cx="79" cy="47" r="4" />
            <circle className="bubble" cx="151" cy="55" r="5" />
          </>
        )}
      </svg>
    </div>
  );
}

function GrowthMeter({ bodySize }) {
  return (
    <div className="growth-meter">
      <strong>🐾 Lớn: {bodySize}/100</strong>
      <ProgressBar value={bodySize / 100} color="#22C55E" />
    </div>
  );
}

function QuestionCard({ question, explanation }) {
  return (
    <article className="question-card">
      <div>
        <span className="question-icon">{question.icon}</span>
        <button className="speaker-button" aria-label="Nghe câu hỏi">
          <Volume2 size={22} />
        </button>
      </div>
      <h2>{question.text}</h2>
      {explanation && <p>{explanation}</p>}
    </article>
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
        <p>
          {result.correctCount}/{result.totalCount} câu đúng
        </p>
        <RewardList reward={result.reward} />
        <button className="primary-button" onClick={onDismiss}>
          <Gift size={18} />
          <span>Nhận quà</span>
        </button>
      </div>
    </div>
  );
}

function NeedPill({ icon, value, color }) {
  return (
    <div className="need-pill">
      <span>{icon}</span>
      <ProgressBar value={value / 100} color={color} />
    </div>
  );
}

function CareButton({ action, onClick }) {
  return (
    <button className="care-button" onClick={onClick}>
      <span>{action.icon}</span>
      <strong>{action.label}</strong>
    </button>
  );
}

function ProfileStat({ icon, label, value }) {
  return (
    <div className="profile-stat">
      <span>{icon}</span>
      <strong>{label}</strong>
      <em>{value}</em>
    </div>
  );
}

function correctPraise(petName, nextCorrectCount) {
  const messages = [
    `Đúng rồi! ${petName} phồng má lớn thêm rồi!`,
    `Hay quá! ${petName} ăn sao và cao thêm một khúc!`,
    `Chuẩn luôn! ${petName} lớn nhanh như thổi!`,
    `Giỏi lắm! ${petName} cười toe và nhảy múa rồi!`,
    `Tuyệt vời! ${petName} vừa được nuôi lớn thêm!`,
  ];
  return messages[Math.max(0, nextCorrectCount - 1) % messages.length];
}

function encouragement(petName) {
  const messages = [
    `${petName} kêu đói rồi, học tiếp lấy đồ ăn nhé!`,
    `Suýt đúng rồi, ${petName} chờ em cứu đói!`,
    `${petName} nói: cố thêm tí nữa, bụng réo rồi!`,
    "Bình tĩnh nhé, làm đúng câu sau để cho ăn!",
    `Sai nhẹ thôi, ${petName} vẫn tin em!`,
  ];
  return messages[Math.floor(Math.random() * messages.length)];
}

function moodForAction(actionId) {
  switch (actionId) {
    case "FEED":
      return "EATING";
    case "WASH":
      return "BATHING";
    case "SLEEP":
      return "SLEEPY";
    case "SING":
      return "SINGING";
    case "PLAY":
    case "DANCE":
      return "DANCING";
    default:
      return "IDLE";
  }
}
