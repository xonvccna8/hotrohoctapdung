import { ArrowLeft, Lock, Check, Play } from "lucide-react";
import { subjects, petById } from "../data.js";
import { isSubjectUnlocked, isSubjectCompleted, completedSubjectsFor } from "../petLogic.js";
import VillageBackground from "../components/VillageBackground.jsx";
import PetArt from "../components/PetArt.jsx";
import { CircleButton } from "../components/SharedUI.jsx";

export default function SubjectHubScreen({ petState, speciesId, onBack, onSelectSubject }) {
  const pet = petById[speciesId];
  const completed = completedSubjectsFor(petState, speciesId);
  const total = subjects.length;

  return (
    <VillageBackground accent={pet.gradient[1]}>
      <div className="screen subject-hub-screen">
        <header className="top-bar">
          <CircleButton label="Quay lại" onClick={onBack}>
            <ArrowLeft size={22} />
          </CircleButton>
          <div className="top-bar-title">
            <h1>{pet.emoji} {pet.displayName}</h1>
            <p>{completed.length}/{total} môn hoàn thành</p>
          </div>
          <div style={{ width: 48 }} />
        </header>

        <div className="hub-pet-stage">
          <PetArt
            petState={{ ...petState, species: speciesId, name: pet.displayName }}
            mood="HAPPY"
            bounce
          />
        </div>

        <div className="hub-progress-bar">
          <span style={{ width: `${(completed.length / total) * 100}%` }} />
        </div>

        <section className="subject-list">
          {subjects.map((subject, index) => {
            const unlocked = isSubjectUnlocked(petState, speciesId, subject.id);
            const done = isSubjectCompleted(petState, speciesId, subject.id);
            return (
              <button
                key={subject.id}
                className={`subject-hub-card ${done ? "done" : ""} ${!unlocked ? "locked" : ""}`}
                style={{ "--from": subject.gradient[0], "--to": subject.gradient[1] }}
                disabled={!unlocked}
                onClick={() => onSelectSubject(subject.id)}
              >
                <span className="subject-hub-num">{index + 1}</span>
                <span className="subject-hub-icon">{subject.icon}</span>
                <span className="subject-hub-info">
                  <strong>{subject.title}</strong>
                  <small>{subject.gameName}</small>
                </span>
                <span className="subject-hub-status">
                  {done ? <Check size={22} /> : !unlocked ? <Lock size={20} /> : <Play size={20} fill="currentColor" />}
                </span>
              </button>
            );
          })}
        </section>
      </div>
    </VillageBackground>
  );
}
