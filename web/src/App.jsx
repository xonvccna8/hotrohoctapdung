import { useEffect, useState } from "react";
import {
  Difficulty,
  rewardFor,
  subjectById,
} from "./data.js";
import { clearSession, loginWithPassword, savedSessionIsValid } from "./auth.js";
import {
  applyReward,
  chooseSpecies,
  careForPet,
  createInitialPetState,
  markSubjectCompleted,
  normalizePetState,
} from "./petLogic.js";

import HomeScreen from "./screens/HomeScreen.jsx";
import SubjectHubScreen from "./screens/SubjectHubScreen.jsx";
import GameScreen from "./screens/GameScreen.jsx";
import ResultScreen from "./screens/ResultScreen.jsx";
import {
  LoginScreen,
  DifficultyScreen,
  PetCareScreen,
  InventoryScreen,
  ProfileScreen,
} from "./screens/OtherScreens.jsx";

const PET_STATE_KEY = "pet_ai_web_pet_state";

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
    return () => { cancelled = true; };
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
    if (reset) setHistory([]);
    else if (!replace) setHistory((items) => [...items, route]);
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
    return <LoginScreen loading={checkingAccess} message={accessMessage} onLogin={handleLogin} />;
  }

  const currentSubject = subjectById[route.subject] || subjectById.MATH;
  const currentAnimal = route.animal || petState.species;

  return (
    <main className="app-shell">
      {/* HOME: Grid of 8 animals */}
      {route.name === "home" && (
        <HomeScreen
          petState={petState}
          onSelectAnimal={(speciesId) => {
            setPetState((s) => chooseSpecies(s, speciesId));
            navigate({ name: "subject-hub", animal: speciesId });
          }}
          onNavigateTab={navigateTab}
        />
      )}

      {/* SUBJECT HUB: 13 subjects for selected animal */}
      {route.name === "subject-hub" && (
        <SubjectHubScreen
          petState={petState}
          speciesId={currentAnimal}
          onBack={goBack}
          onSelectSubject={(subjectId) =>
            navigate({ name: "difficulty", subject: subjectId, animal: currentAnimal })
          }
        />
      )}

      {/* DIFFICULTY: Easy / Medium */}
      {route.name === "difficulty" && (
        <DifficultyScreen
          config={currentSubject}
          onBack={goBack}
          onChoose={(difficulty) =>
            navigate({ name: "game", subject: currentSubject.id, difficulty, animal: currentAnimal })
          }
        />
      )}

      {/* GAME: Questions + Retry wrong answers */}
      {route.name === "game" && (
        <GameScreen
          key={`${route.subject}-${route.difficulty}-${currentAnimal}`}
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
              animal: currentAnimal,
            };
            setLatestResult(result);
            // Mark subject completed & apply reward
            setPetState((state) => {
              const rewarded = applyReward(state, reward, correctCount, currentSubject.id);
              return markSubjectCompleted(rewarded, currentAnimal, currentSubject.id);
            });
            navigate({ name: "result", animal: currentAnimal }, { reset: true });
          }}
        />
      )}

      {/* RESULT */}
      {route.name === "result" && (
        <ResultScreen
          result={latestResult}
          petState={petState}
          onContinue={() => navigate({ name: "subject-hub", animal: currentAnimal }, { reset: true })}
          onHome={() => navigate({ name: "home" }, { reset: true })}
          onCare={() => navigate({ name: "pet-care" }, { reset: true })}
          onNavigateTab={navigateTab}
        />
      )}

      {/* PET CARE */}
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

      {/* INVENTORY */}
      {route.name === "inventory" && (
        <InventoryScreen
          petState={petState}
          onBackToPet={() => navigate({ name: "pet-care" })}
          onNavigateTab={navigateTab}
        />
      )}

      {/* PROFILE */}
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
