import "dotenv/config";
import { readFile } from "node:fs/promises";
import { pool } from "./db.js";

const cards = JSON.parse(await readFile(new URL("../data/delta-reign.json", import.meta.url), "utf8"));
try {
  for (const card of cards) {
    await pool.query(
      `INSERT INTO pokemon_cards
       (id,name,expansion_code,expansion_name,card_number,category,types,rarity,image_url)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9)
       ON CONFLICT (id) DO UPDATE SET
         name=EXCLUDED.name, category=EXCLUDED.category, rarity=EXCLUDED.rarity,
         image_url=EXCLUDED.image_url`,
      [card.id,card.name,card.expansionCode,card.expansionName,card.cardNumber,card.category,card.types,card.rarity,card.imageUrl]
    );
  }
  console.log(`Seeded ${cards.length} Delta Reign cards`);
} finally { await pool.end(); }
