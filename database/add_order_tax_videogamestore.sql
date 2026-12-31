-- Adds the tax_amount column to the orders table. Run this once on a database
-- made before sales tax was added. Orders that already exist get 0.00.
-- Safe to run more than once: if the column is there, nothing happens.
-- Never deletes anything.

USE videogamestore;

SET @change = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'videogamestore'
          AND table_name = 'orders'
          AND column_name = 'tax_amount'
    ),
    'SELECT ''The tax_amount column is already there.'' AS result',
    'ALTER TABLE orders ADD COLUMN tax_amount DECIMAL(10, 2) NOT NULL DEFAULT 0 AFTER shipping_amount'
);

PREPARE change_orders FROM @change;
EXECUTE change_orders;
DEALLOCATE PREPARE change_orders;
