/* Name: Kiara Saahfon
 * Student Number: 300290520
 * Name: Emily Cheng
 * Student Number: 300299745
 */

package main

import (
	"fmt"
	"image"
	_ "image/jpeg"
	"log"
	"math"
	"os"
	"path/filepath"
	"strings"
	"sync"
	"time"
)

type Histo struct {
	Name string
	H    []float64
}

type Similarity struct {
	Score float64
	Name  string
}

func computeHistogram(imagePath string, depth int) (Histo, error) {
	//read file
	file, error := os.Open(imagePath)
	if error != nil {
		log.Fatal(error) //if error
	}
	defer file.Close()

	image, _, err := image.Decode(file)
	if err != nil {
		log.Fatal(err)
	}

	//get dimensions
	rectangle := image.Bounds()
	width := rectangle.Max.X
	height := rectangle.Max.Y

	//create histogram array
	bins := math.Pow(2, float64(depth*3))
	histogram := make([]float64, int(bins))

	//fill histogram
	for x := 0; x < width; x++ {
		for y := 0; y < height; y++ {
			r, g, b, _ := image.At(x, y).RGBA() //pixel value in unit32
			//shift by 8 for [0, 225], then 8 - depth
			r >>= 8
			r >>= (8 - depth)
			g >>= 8
			g >>= (8 - depth)
			b >>= 8
			b >>= (8 - depth)

			//add to histogram array
			index := int((r << (2 * depth)) + (g << depth) + b)
			histogram[index]++
		}
	}
	normalizeHistogram(histogram)

	histo := Histo{imagePath, histogram}
	return histo, nil
}

func computeHistograms(args []string, imagePaths []string, depth int, hChan chan<- Histo) {
	for _, path := range imagePaths {
		fullPath := filepath.Join(args[2], path)
		hist, err := computeHistogram(fullPath, depth)
		if err != nil {
			log.Fatal(err)
		}
		hChan <- hist
	}
}

func normalizeHistogram(histogram []float64) {
	total := 0.0
	for _, value := range histogram {
		total += value
	}
	for i := range histogram {
		histogram[i] /= total
	}
}

func compareHistogram(histogram1 Histo, histogram2 Histo) float64 {
	if len(histogram1.H) != len(histogram2.H) {
		log.Fatal("Histograms must have the same length")
	}

	var sum float64
	for i := range histogram1.H {
		sum += math.Min(histogram1.H[i], histogram2.H[i])
	}
	return sum
}

// Split splits a list into smaller chunks.
func Split(list []string, size int) [][]string {
	var splitList [][]string
	chunkSize := (len(list) + size - 1) / size // Calculate the chunk size

	for i := 0; i < len(list); i += chunkSize {
		end := i + chunkSize
		if end > len(list) {
			end = len(list)
		}
		splitList = append(splitList, list[i:end])
	}
	return splitList
}

func Insert(list []Similarity, similarityScore Similarity) []Similarity {
	if len(list) == 0 {
		return []Similarity{similarityScore}
	}
	for i, score := range list {
		if similarityScore.Score > score.Score {
			return append(list[:i], append([]Similarity{similarityScore}, list[i:]...)...)
		}
	}
	return append(list, similarityScore)
}

func main() {
	start := time.Now()
	//get list of all image filenames
	args := os.Args
	if len(args) < 3 {
		fmt.Println("Usage: go run SimilaritySearch.go <query_image_filename> <image_dataset_directory>")
		return
	}
	queryImage := filepath.Join("imageDataset2_15_20\\" + filepath.Base(args[1]))

	files, err := os.ReadDir(args[2])
	if err != nil {
		log.Fatal(err)
	}

	var listofFiles []string
	for _, file := range files {
		if file.IsDir() {
			continue
		}
		if strings.HasSuffix(file.Name(), ".jpg") {
			listofFiles = append(listofFiles, file.Name())
		}
	}

	//make channel of histograms and computer histogram for each
	K := 2 //number of threads
	histogramChan := make(chan Histo, len(listofFiles))

	var wg sync.WaitGroup
	sem := make(chan struct{}, K) // Semaphore to limit concurrency

	for _, path := range listofFiles {
		sem <- struct{}{} // Acquire semaphore
		wg.Add(1)
		go func(path string) {
			defer func() {
				<-sem // Release semaphore
				wg.Done()
			}()
			fullPath := filepath.Join(args[2], path)
			hist, err := computeHistogram(fullPath, 3)
			if err != nil {
				log.Println(err)
				return
			}
			histogramChan <- hist
		}(path)
	}

	go func() {
		wg.Wait()
		close(histogramChan)
	}()

	queryHistogram, err := computeHistogram(args[1], 3)
	if err != nil {
		log.Fatal(err)
	}

	//compute similarity
	var similarityList []Similarity
	for hist := range histogramChan {
		similarity := compareHistogram(queryHistogram, hist)
		newSim := Similarity{similarity, hist.Name}
		if hist.Name != queryImage {
			similarityList = Insert(similarityList, newSim)
		}
		//fmt.Println(similarityList)
		//fmt.Printf("Similarity Score: %f\n", similarity)
	}

	//return the most similar images
	for i := 0; i < 5; i++ {
		fmt.Println(similarityList[i].Name)
	}
	elapsed := time.Since(start)
	fmt.Printf("Execution time: %s\n", elapsed)
}
