-- Remove dummy seeded SVG image entries that have no backing files on disk
DELETE FROM product_images
WHERE image_url LIKE '/uploads/seed/%';
