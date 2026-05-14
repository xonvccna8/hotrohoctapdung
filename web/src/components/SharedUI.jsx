import { ArrowLeft, Dumbbell, Heart, Utensils, Volume2 } from "lucide-react";

export function TopBar({ title, subtitle, onBack }) {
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

export function CircleButton({ label, onClick = () => {}, children }) {
  return (
    <button className="circle-button" aria-label={label} title={label} onClick={onClick}>
      {children}
    </button>
  );
}

export function TopCounter({ icon, value }) {
  return (
    <div className="top-counter">
      {icon}
      <span>{value}</span>
    </div>
  );
}

export function ProgressBar({ value, color }) {
  return (
    <span className="progress-track" style={{ "--color": color }}>
      <span style={{ width: `${Math.max(0, Math.min(1, value)) * 100}%` }} />
    </span>
  );
}

export function StatusRow({ happiness, hunger, health }) {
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
      <span>{icon}{label}</span>
      <ProgressBar value={value / 100} color={color} />
    </div>
  );
}

export function NeedPill({ icon, value, color }) {
  return (
    <div className="need-pill">
      <span>{icon}</span>
      <ProgressBar value={value / 100} color={color} />
    </div>
  );
}

export function GrowthMeter({ bodySize }) {
  return (
    <div className="growth-meter">
      <strong>🐾 Lớn: {bodySize}/100</strong>
      <ProgressBar value={bodySize / 100} color="#22C55E" />
    </div>
  );
}
