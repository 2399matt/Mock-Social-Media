package main

import (
	"encoding/json"
	"log"
	"net"
	"net/http"
	"net/http/httputil"
	url2 "net/url"
	"os"
	"path/filepath"
	"time"
)

type AngularHandler struct {
	Dir   string
	Index string
}

type BackendHandler struct {
	Proxy *httputil.ReverseProxy
	Limiter *RateLimiter
}

type Config struct {
	BackendUrl      string `json:"backendUrl"`
	FrontendDir     string `json:"frontendDir"`
	Index           string `json:"index"`
	Port            string `json:"port"`
	MaxTokens       float64    `json:"maxTokens"`
	RefillRate      float64    `json:"refillRate"`
	CleanupInterval string `json:"cleanupInterval"`
}

func LoadConfig() *Config {
	var file *os.File
	var err error
	if file, err = os.Open("./config.json"); err != nil {
		log.Fatalf("unable to access config file: %v", err)
	}
	config := &Config{}
	if err = json.NewDecoder(file).Decode(config); err != nil {
		log.Fatalf("unable to decode config: %v", err)
	}
	return config
}

func (ah *AngularHandler) Serve(w http.ResponseWriter, r *http.Request) {
	log.Printf("Angular Handler: %s", r.URL.Path)
	indexPath := filepath.Join(ah.Dir, ah.Index)
	path := filepath.Join(ah.Dir, r.URL.Path)
	file, err := os.Stat(path)
	if os.IsNotExist(err) || file.IsDir() {
		log.Println("Serving index")
		http.ServeFile(w, r, indexPath)
		return
	} else if err != nil {
		log.Println("Reading disk failed")
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}
	log.Println("Serving static content")
	http.FileServer(http.Dir(ah.Dir)).ServeHTTP(w, r)
}

func (b *BackendHandler) Serve(w http.ResponseWriter, r *http.Request) {
	if key, _, err := net.SplitHostPort(r.RemoteAddr); err != nil {
		log.Printf("unable to parse ip: %v", err)
	} else {
		log.Printf("Api call from %s\n", key)
		if !b.Limiter.IsAllowed(key) {
			log.Println("Blocking request..")
			http.Error(w, "Too many requests", http.StatusTooManyRequests)
			return
		}
	}
	b.Proxy.ServeHTTP(w,r)
}

func main() {
	mux := http.NewServeMux()
	config := LoadConfig()
	limiter := NewLimiter(config.MaxTokens, config.RefillRate)
	interval, err := time.ParseDuration(config.CleanupInterval)
	if err != nil {
		log.Printf("Unable to start rate limiter cleanup function: %v", err)
	} else {
		go limiter.Cleanup(interval)
	}
	ah := &AngularHandler{config.FrontendDir, config.Index}
	url, err := url2.Parse(config.BackendUrl)
	if err != nil {
		log.Fatalf("unable to parse backend url: %v", err)
	}

	proxy := httputil.NewSingleHostReverseProxy(url)
	backendHandler := &BackendHandler{proxy, limiter}
	mux.Handle("/avatars/", backendHandler.Proxy)
	mux.HandleFunc("/api/", backendHandler.Serve)
	mux.HandleFunc("/", ah.Serve)
	log.Printf("Listening on %s...", config.Port)
	log.Fatal(http.ListenAndServe(config.Port, mux))
}
