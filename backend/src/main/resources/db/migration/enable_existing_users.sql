UPDATE users
SET enabled = 1
WHERE enabled IS NULL
   OR enabled = 0;
