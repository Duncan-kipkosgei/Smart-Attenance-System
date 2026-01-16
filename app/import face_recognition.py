import face_recognition
import cv2
import os
import numpy as np

# Folder containing known faces
KNOWN_FACES_DIR = "dataset"
TOLERANCE = 0.5
MODEL = "hog"  # use "cnn" if you have a powerful GPU

known_faces = []
known_names = []

print("[INFO] Loading known faces...")

# Load known faces
for filename in os.listdir(KNOWN_FACES_DIR):
    if filename.lower().endswith((".png", ".jpg", ".jpeg")):
        path = os.path.join(KNOWN_FACES_DIR, filename)
        name = os.path.splitext(filename)[0]

        image = face_recognition.load_image_file(path)
        encodings = face_recognition.face_encodings(image)

        if len(encodings) == 0:
            print(f"[WARNING] No face found in {filename}")
            continue

        known_faces.append(encodings[0])
        known_names.append(name)
        print(f"[OK] Loaded {name}")

print("[INFO] Starting camera...")

# Start webcam
video = cv2.VideoCapture(0)

while True:
    ret, frame = video.read()
    if not ret:
        print("[ERROR] Failed to access camera")
        break

    # Convert to RGB
    rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

    # Find faces
    face_locations = face_recognition.face_locations(rgb_frame, model=MODEL)
    face_encodings = face_recognition.face_encodings(rgb_frame, face_locations)

    # Compare faces
    for face_encoding, face_location in zip(face_encodings, face_locations):
        results = face_recognition.compare_faces(known_faces, face_encoding, TOLERANCE)
        name = "Unknown"

        if True in results:
            match_index = results.index(True)
            name = known_names[match_index]

        top, right, bottom, left = face_location

        # Draw rectangle
        cv2.rectangle(frame, (left, top), (right, bottom), (0, 255, 0), 2)

        # Draw name
        cv2.putText(frame, name, (left, top - 10),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.9, (0, 255, 0), 2)

    cv2.imshow("Face Recognition - Press Q to Exit", frame)

    # Press Q to quit
    if cv2.waitKey(1) & 0xFF == ord("q"):
        break

video.release()
cv2.destroyAllWindows()
