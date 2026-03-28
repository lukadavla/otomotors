/**
 * Order and keys aligned with com.otomotors.domain.CarPart.
 * SearchHit merges the same fields plus `score` (@JsonUnwrapped).
 */
export const CAR_PART_FIELDS = [
  ['id', 'ID'],
  ['sku', 'SKU'],
  ['exactSku', 'Exact SKU'],
  ['titleKa', 'Title (KA)'],
  ['finaName', 'FINA name'],
  ['make', 'Make'],
  ['model', 'Model'],
  ['category', 'Category'],
  ['yearFrom', 'Year from'],
  ['yearTo', 'Year to'],
  ['partTypeEn', 'Part type (EN)'],
  ['oemNumber', 'OEM number'],
  ['compatibleYears', 'Compatible years'],
  ['brand', 'Brand'],
  ['trimLevels', 'Trim levels'],
  ['crossRefSkus', 'Cross-ref SKUs'],
  ['price', 'Price'],
  ['stock', 'Stock'],
  ['shelf', 'Shelf'],
  ['imageUrl', 'Image URL'],
];
