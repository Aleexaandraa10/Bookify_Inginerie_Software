import { GoogleGenerativeAI } from "@google/generative-ai";

const genAI = new GoogleGenerativeAI(process.env.GEMINI_API_KEY);

export const generateBookSummary = async (req, res) => {
  try {
    const { title, author, text } = req.body;

    if (!title || !text) {
      return res.status(400).json({ error: "title and text are required" });
    }

    const modelId = process.env.GEMINI_MODEL || "gemini-2.5-flash";
    const model = genAI.getGenerativeModel({ model: modelId });

    const prompt = `
        Summarize the book content below so the user can recall it quickly.

        Output format (IMPORTANT):
        - Write 3–4 bullet points, each starting with "* ".
        - Then add exactly one final line:
        Ideal for readers who: <one short generic sentence>

        Rules:
        - Keep bullet points concise (1 sentence each).
        - Avoid spoilers and plot-specific details (no character names, no unique events, no locations).
        - The final "Ideal for readers who:" must be GENRE/VIBE only (e.g., fantasy, romance, mystery, humor, adventure, found family, high-stakes, magic).
        - Do NOT mention specific characters, organizations, or book-specific nouns in the final line.
        - If content is too short, summarize what is available.

        Book:
        Title: ${title}
        Author: ${author || "Unknown"}

        Content:
        ${text}
        `.trim();

    const result = await model.generateContent(prompt);
    const summary = result.response.text()?.trim() || "";

    if (!summary) {
      return res.status(500).json({ error: "Gemini returned empty summary" });
    }

    return res.status(200).json({ summary });
  } catch (err) {
    const status = err?.status || 500;
    const message = err?.message || "Internal server error";
    console.error("generateBookSummary error:", status, message);
    return res.status(status).json({ error: message });
  }
};
