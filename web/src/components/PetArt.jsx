import { petById } from "../data.js";
import { growthScale } from "../petLogic.js";

export default function PetArt({ petState, mood = "IDLE", bounce = false, compact = false }) {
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
        <text className="level-text" x="139" y="147">{petState.level || 1}</text>
        {(mood === "DANCING" || mood === "SINGING") && (
          <>
            <text className="music-note pink" x="165" y="50">♪</text>
            <text className="music-note blue" x="45" y="66">♫</text>
          </>
        )}
        {(mood === "EATING" || mood === "HUNGRY") && (
          <text className="food-note" x="49" y="176">{mood === "EATING" ? "🍚" : "đói"}</text>
        )}
        {mood === "SLEEPY" && <text className="sleep-note" x="164" y="49">Z</text>}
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
