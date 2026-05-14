export default function VillageBackground({ children, accent = "#65A30D" }) {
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
