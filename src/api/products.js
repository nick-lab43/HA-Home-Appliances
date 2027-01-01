const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/[/]$/, '')

export async function fetchProducts() {
  const response = await fetch(`${API_BASE_URL}/api/products`, {
    headers: { Accept: 'application/json' },
  })

  if (!response.ok) {
    throw new Error(`The product API returned HTTP ${response.status}.`)
  }

  const products = await response.json()
  if (!Array.isArray(products)) {
    throw new Error('The product API returned an unexpected response.')
  }

  return products.map(product => ({
    id: product.id,
    sku: product.sku,
    name: product.name,
    brand: product.brand,
    category: product.category,
    description: product.description,
    price: Number(product.price),
    stock: Number(product.stock),
    image: product.image,
    active: product.active,
  }))
}
