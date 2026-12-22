import React, { useEffect, useRef, useState } from 'react';
import { Camera, CameraOff, Upload } from 'lucide-react';
import { Html5Qrcode } from 'html5-qrcode';

interface QrScannerBoxProps {
  onDetected: (token: string) => void;
}

export const QrScannerBox: React.FC<QrScannerBoxProps> = ({ onDetected }) => {
  const [scanning, setScanning] = useState(false);
  const [scanError, setScanError] = useState('');
  const scannerRef = useRef<Html5Qrcode | null>(null);
  const activeRef = useRef(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const stopCamera = async () => {
    if (scannerRef.current && activeRef.current) {
      try {
        await scannerRef.current.stop();
        scannerRef.current.clear();
      } catch {
        // Ignore stop errors if already stopped
      }
    }
    activeRef.current = false;
    setScanning(false);
  };

  useEffect(() => {
    return () => {
      if (scannerRef.current && activeRef.current) {
        scannerRef.current.stop().catch(() => {});
      }
    };
  }, []);

  const startCamera = async () => {
    setScanError('');
    try {
      const cameras = await Html5Qrcode.getCameras();
      if (!cameras || cameras.length === 0) {
        setScanError('No camera detected. You can upload a QR image instead.');
        return;
      }

      const qr = new Html5Qrcode('sems-qr-camera-region');
      scannerRef.current = qr;
      setScanning(true);
      activeRef.current = true;

      const cameraConfig = cameras[0].id;
      await qr.start(
        cameraConfig,
        { fps: 10, qrbox: { width: 220, height: 220 } },
        async (decodedText) => {
          await stopCamera();
          onDetected(decodedText.trim());
        },
        () => {
          // Ignore per-frame decode misses while scanning
        }
      );
    } catch (err: unknown) {
      activeRef.current = false;
      setScanning(false);
      const message = err instanceof Error ? err.message : 'Unable to access camera';
      setScanError(`Camera error: ${message}`);
    }
  };

  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setScanError('');

    if (activeRef.current) {
      await stopCamera();
    }

    try {
      const fileScanner = new Html5Qrcode('sems-qr-file-region');
      const decodedText = await fileScanner.scanFile(file, false);
      fileScanner.clear();
      onDetected(decodedText.trim());
    } catch {
      setScanError('Could not detect a valid QR code in that image.');
    } finally {
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  };

  return (
    <div className="mt-3 space-y-3">
      <div className="flex flex-wrap gap-2">
        {!scanning ? (
          <button
            type="button"
            onClick={startCamera}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[#4F46E5] px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-700"
          >
            <Camera className="h-4 w-4" />
            <span>Start Camera Scan</span>
          </button>
        ) : (
          <button
            type="button"
            onClick={stopCamera}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[#DC2626] px-3.5 py-2 text-xs font-semibold text-white hover:bg-red-700"
          >
            <CameraOff className="h-4 w-4" />
            <span>Stop Camera</span>
          </button>
        )}

        <label className="inline-flex cursor-pointer items-center gap-1.5 rounded-xl bg-[#F59E0B] px-3.5 py-2 text-xs font-bold text-[#111827] hover:bg-amber-400">
          <Upload className="h-4 w-4" />
          <span>Scan QR Image</span>
          <input
            ref={fileInputRef}
            type="file"
            accept="image/*"
            onChange={handleFileUpload}
            className="hidden"
          />
        </label>
      </div>

      <div
        id="sems-qr-camera-region"
        className={scanning ? 'overflow-hidden rounded-xl border border-slate-200 bg-black' : 'hidden'}
      />
      <div id="sems-qr-file-region" className="hidden" />

      {scanError && (
        <p className="rounded-lg bg-red-50 p-2 text-xs font-medium text-[#DC2626]">{scanError}</p>
      )}
    </div>
  );
};
