import { useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from '/vite.svg'
import './App.css'
import RealEstateOptimization from './page/UploadPage'
import { Outlet } from 'react-router-dom'

export function App() {

  return (
    <>
     <Outlet/>
    </>
  )
}


export default App
