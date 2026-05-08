from fastapi import FastAPI
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer

app = FastAPI()

model = SentenceTransformer("all-MiniLM-L6-v2")

class EmbeddingRequest(BaseModel):
    text: str

class EmbeddingResponse(BaseModel):
    embedding: list[float]

@app.post("/embedding", response_model=EmbeddingResponse)
def generate_embedding(req: EmbeddingRequest):
    embedding = model.encode(req.text).tolist()
    return {"embedding": embedding}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(
        "embedding_service:app",
        host="0.0.0.0",
        port=5000
    )
