import React, { useState } from "react";
import * as XLSX from "xlsx";
import "./test.css";
import { uploadFile } from "../service/mainService";
import { useNavigate } from "react-router-dom";

export default function RealEstateOptimization() {
const [workbook, setWorkbook] = useState(null);
const [sheetName, setSheetName] = useState("");
const navigate = useNavigate();
  const [formData, setFormData] = useState({
    swarmSize: 50,
    maxIter: 5000,
    archiveSize: 50,
    dimensions: 1,
    file: null
  });

  const [preview, setPreview] = useState({
    headers: [],
    rows: []
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleFileChange = (e) => {
  const file = e.target.files[0];
  if (!file) return;

  setFormData(prev => ({ ...prev, file }));

  const reader = new FileReader();
  reader.onload = (evt) => {
    const data = new Uint8Array(evt.target.result);
    const wb = XLSX.read(data, { type: "array" });

    setWorkbook(wb);

    // default to first sheet
    const firstSheet = wb.SheetNames[0];
    setSheetName(firstSheet);
    loadSheetPreview(wb, firstSheet);
  };

  reader.readAsArrayBuffer(file);
};


  const handleSubmit = async (e) => {
    e.preventDefault();

    const data = new FormData();
    data.append("swarmSize", formData.swarmSize);
    data.append("maxIter", formData.maxIter);
    data.append("archiveSize", formData.archiveSize);
    data.append("dimensions", formData.dimensions);
    data.append("file", formData.file);

    try {
      const response = await fetch("/api/smpso/run", {
        method: "POST",
        body: data
      });

      if (!response.ok) throw new Error("SMPSO failed");
      alert("Property matching completed successfully!");
    } catch (err) {
      alert("Error running SMPSO");
      console.error(err);
    }
  };
const loadSheetPreview = (wb, name) => {
  const worksheet = wb.Sheets[name];
  const json = XLSX.utils.sheet_to_json(worksheet, {
    header: 1,
    raw: false
  });

  if (json.length > 0) {
    setPreview({
      headers: json[0],
      rows: json.slice(1, 50) // show more rows, scroll handles rest
    });
  }
};

  return (
    <>
      <header className="topbar">
        <div className="logo">🏠 RealtyOptimize</div>
      </header>

      <div className="container">
        <div className="page-header">
          <h1>Bulk Property Matching</h1>
          <p>Upload property data and optimize buyer–seller matching</p>
        </div>

        <form className="card" onSubmit={handleSubmit}>

          {/* Excel Upload */}
          <section className="section">
            <h2>Upload Excel file</h2>

            <label className="upload-box">
              <input
                type="file"
                accept=".xls,.xlsx"
                onChange={handleFileChange}
                required
              />
              <span>📄 Drop Excel file here or <strong>browse</strong></span>
            </label>
          </section>
          {workbook && (
  <div className="sheet-selector">
    <label>Excel Sheet</label>
    <select
      value={sheetName}
      onChange={(e) => {
        setSheetName(e.target.value);
        loadSheetPreview(workbook, e.target.value);
      }}
    >
      {workbook.SheetNames.map(name => (
        <option key={name} value={name}>
          {name}
        </option>
      ))}
    </select>
  </div>
)}

          {/* PREVIEW TABLE */}
          {preview.headers.length > 0 && (
            <section className="section">
              <h2>Preview Data</h2>
              <div className="table-wrapper">
                <table className="preview-table">
                  <thead>
                    <tr>
                      {preview.headers.map((h, i) => (
                        <th key={i}>{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {preview.rows.map((row, i) => (
                      <tr key={i}>
                        {preview.headers.map((_, j) => (
                          <td key={j}>{row[j]}</td>
                        ))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          )}

          {/* SMPSO Parameters */}
          <section className="section">
            <h2>Optimization Settings</h2>

            <div className="grid">
              <div className="form-group">
                <label>Swarm Size</label>
                <input type="number" name="swarmSize" value={formData.swarmSize} onChange={handleChange} />
              </div>

              <div className="form-group">
                <label>Max Iterations</label>
                <input type="number" name="maxIter" value={formData.maxIter} onChange={handleChange} />
              </div>

              <div className="form-group">
                <label>Archive Size</label>
                <input type="number" name="archiveSize" value={formData.archiveSize} onChange={handleChange} />
              </div>

              <div className="form-group">
                <label>Dimensions</label>
                <input type="number" name="dimensions" value={formData.dimensions} onChange={handleChange} />
              </div>
            </div>
          </section>

          <div className="action">
            <button type="button" onClick={async ()=>{
                let res = await uploadFile(formData);
                if(res.status==200){
                    return navigate(`/result?filename=${res.data.filename}`)
                }
            }}>Run Property Matching</button>
          </div>

        </form>
      </div>

      <footer className="footer">
        © 2025 RealtyOptimize · Intelligent Real Estate Matching
      </footer>
    </>
  );
}
