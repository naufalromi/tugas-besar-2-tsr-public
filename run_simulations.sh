#!/bin/bash

# Script untuk menjalankan simulasi game sebanyak 100 kali
# Pastikan project sudah di-build sebelumnya dengan 'mvn clean compile'

for i in {1..100}
do
   echo "Running simulation $i/100..."
   # Menjalankan game, aplikasi akan otomatis menutup sendiri setelah selesai
   mvn javafx:run -q
   echo "Simulation $i finished."
done

echo "Semua simulasi selesai."
