// photos from Wikimedia Commons (free licence), key = grocery id
const COMMONS = 'https://commons.wikimedia.org/wiki/Special:FilePath/';

const IMAGES: { [groceryId: number]: string } = {
  1: 'Milk glass.jpg',
  2: 'A bowl of rice.jpg',
  3: 'Basmati Rice India, raw.jpg',
  4: 'Tur Dal.JPG',
  6: 'Panir Paneer Indian cheese fresh.jpg',
  7: 'Block of butter in butter dish.jpg',
  8: 'Curd.jpg',
  9: 'Red Apple.jpg',
  10: 'Yellow banana on the tray.jpg',
  11: 'Mangos - single and halved.jpg',
  12: 'Bright red tomato and cross section02.jpg',
  13: 'Potatoes 2.jpg',
  14: 'Red Onion on White.JPG',
  15: 'Vegan no-knead whole wheat bread loaf, sliced, September 2010.jpg',
  16: 'Orange juice 1 edit1.jpg',
  17: 'Green Tea in Turkish Cup and Saucer 01.jpg',
  18: 'Bottle 1 liter Sunflower refined oil.jpg',
  19: 'Atta flour.jpg',
  20: 'Moong Dal.jpg',
};

// image url for a product, '' if we have no photo (then page shows an icon)
export function productImage(groceryId: number): string {
  let file = IMAGES[groceryId];
  if (!file) {
    return '';
  }
  return COMMONS + encodeURIComponent(file) + '?width=300';
}
