const MAX_SIDE = 1600; // pixels
const JPEG_QUALITY = 0.85;

/**
 * Redraws the photo as a smaller JPEG. The metadata, such as the location, stays behind.
 */
export async function shrinkImage(file: File): Promise<Blob> {
  const image = await createImageBitmap(file).catch(() => {
    throw new UnreadableImageError();
  });

  const scale = Math.min(1, MAX_SIDE / Math.max(image.width, image.height));
  const canvas = document.createElement('canvas');
  canvas.width = Math.round(image.width * scale);
  canvas.height = Math.round(image.height * scale);

  const context = canvas.getContext('2d')!;
  context.fillStyle = 'white'; // JPEG has no transparency
  context.fillRect(0, 0, canvas.width, canvas.height);
  context.drawImage(image, 0, 0, canvas.width, canvas.height);
  image.close();

  return new Promise((resolve, reject) =>
    canvas.toBlob((blob) => (blob ? resolve(blob) : reject(new UnreadableImageError())), 'image/jpeg', JPEG_QUALITY),
  );
}

export class UnreadableImageError extends Error {}
