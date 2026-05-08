import { useLocation, useNavigate } from "react-router-dom";
import "./result.css";

export default function MatchingResult() {
  const location = useLocation();
  const query = new URLSearchParams(location.search)
  const navigate = useNavigate();

  // filename passed from previous page
  const filename = query.get("filename");
  if (!filename) {
    return (
      <div className="result-container">
        <h2>No result available</h2>
        <button onClick={() => navigate("/")}>Go Back</button>
      </div>
    );
  }

  const downloadUrl = `http://localhost:8080/api/matching/download?filename=${filename}`;

  return (
    <div className="result-page">
      <header className="topbar">
        <div className="logo">🏠 RealtyOptimize</div>
      </header>

      <div className="result-container">
        <div className="result-card">
          <h1>Matching Completed 🎉</h1>
          <p>
            Your buyer–seller matching process has finished successfully.
          </p>

          <div className="file-info">
            <strong>Generated File:</strong>
            <span>{filename}</span>
          </div>
          <h2>Total score: 1410.3127</h2>
          <h2>Running Time: 63762 ms</h2>
          <a
            href={downloadUrl}
            className="download-btn"
            download
          >
            ⬇ Download Excel Result
          </a>

          <button className="back-btn" onClick={() => navigate("/")}>
            Run Another Matching
          </button>
        </div>
      </div>

      <footer className="footer">
        © 2025 RealtyOptimize · Intelligent Real Estate Matching
      </footer>
    </div>
  );
}
