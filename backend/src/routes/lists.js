import { Router } from "express";
import { authenticate } from "../middleware/auth.js";
import { query } from "../db.js";

const router = Router();
router.use(authenticate);

function listRoutes(table, prefix) {
  const r = Router();
  r.get("/", async (req, res, next) => {
    try {
      const result = await query(
        `SELECT c.id, c.name, c.expansion_code, c.expansion_name, c.card_number, c.category, c.types, c.rarity, c.image_url
         FROM ${table} e JOIN pokemon_cards c ON c.id = e.card_id
         WHERE e.user_id = $1 ORDER BY e.created_at DESC`,
        [req.user.sub]
      );
      return res.json({ cards: result.rows });
    } catch (error) { return next(error); }
  });
  r.post("/:cardId", async (req, res, next) => {
    try {
      const result = await query(
        `INSERT INTO ${table} (user_id, card_id) SELECT $1, id FROM pokemon_cards WHERE id = $2
         ON CONFLICT (user_id, card_id) DO NOTHING RETURNING card_id`,
        [req.user.sub, req.params.cardId]
      );
      if (!result.rowCount) {
        const exists = await query("SELECT id FROM pokemon_cards WHERE id = $1", [req.params.cardId]);
        if (!exists.rowCount) return res.status(404).json({ message: "Card not found" });
      }
      return res.status(200).json({ message: `${prefix} updated` });
    } catch (error) { return next(error); }
  });
  r.delete("/:cardId", async (req, res, next) => {
    try {
      await query(`DELETE FROM ${table} WHERE user_id = $1 AND card_id = $2`, [req.user.sub, req.params.cardId]);
      return res.json({ message: `${prefix} entry removed` });
    } catch (error) { return next(error); }
  });
  return r;
}

router.use("/collection", listRoutes("collection_entries", "Collection"));
router.use("/wishlist", listRoutes("wishlist_entries", "Wishlist"));
export default router;
